package app.hotspotauto.fyt;

import android.bluetooth.*;
import android.content.*;
import android.media.AudioManager;
import android.os.*;

final class StandardPulse extends AndroidLink {
  final boolean radio;
  final Handler h = new Handler(Looper.getMainLooper());
  boolean closed, linked;
  long last = -60000, deadline, linkedAt;

  enum Phase {
    IDLE,
    RESET,
    POWER_UP,
    WAIT,
    RELEASE
  }

  Phase phase = Phase.IDLE;

  StandardPulse(Monitor m, boolean radio) {
    super(m);
    this.radio = radio;
  }

  static boolean single(Context c, String id) {
    java.util.Map<String, String> pairs = devices(c);
    return Policy.single(pairs.size(), pairs.containsKey(id));
  }

  void bind() {
    super.bind();
    if (registered) note("Pulso pronto • teste com o carro parado");
  }

  void ignition(String reason) {
    startedThisBoot = true;
    request(true);
  }

  void cancelStart() {
    last = -60000;
    if (busy && (phase == Phase.RESET || phase == Phase.POWER_UP)) finish("Partida interrompida");
  }

  void request(boolean test) {
    h.post(
        () -> {
          if (closed
              || busy
              || !Monitor.on(m)
              || !m.getSystemService(PowerManager.class).isInteractive()
              || (!test && ((Monitor) m).hasNetwork())) return;
          long now = SystemClock.elapsedRealtime();
          if (now - last < 25000) {
            note("Pulso recente • aguarde alguns segundos");
            return;
          }
          if (!registered || !permitted(m) || adapter(m) == null) {
            note("Confira o Bluetooth e a permissão");
            return;
          }
          if (call()) {
            note("Pulso adiado • áudio em uso");
            return;
          }
          busy = true;
          last = now;
          try {
            BluetoothAdapter b = adapter(m);
            if (radio) {
              if (!Monitor.prefs(m).getBoolean("radioConsent", false)) {
                finish("Autorize o pulso em Ajustes");
                return;
              }
              if (b.getState() == BluetoothAdapter.STATE_OFF) {
                powerUp();
                return;
              }
              if (b.getState() != BluetoothAdapter.STATE_ON || !single(m, selected())) {
                finish("É necessário um único iPhone pareado");
                return;
              }
              if (linked) {
                waitForLink();
                return;
              }
              if (!b.disable()) {
                finish("Android recusou desligar o Bluetooth");
                return;
              }
              enter(Phase.RESET, 12000, "Reiniciando Bluetooth da central");
            } else {
              if (!b.isEnabled() || !Association.allowed(m).contains(selected())) {
                finish("Ative o Bluetooth e autorize o iPhone");
                return;
              }
              if (!linked && !Association.command(m, selected(), true)) {
                finish("Android recusou a conexão");
                return;
              }
              waitForLink();
            }
          } catch (Exception e) {
            finish("Controle indisponível • confira o Bluetooth");
          }
        });
  }

  boolean call() {
    return m.getSystemService(AudioManager.class).getMode() != AudioManager.MODE_NORMAL;
  }

  void enter(Phase p, long timeout, String status) {
    phase = p;
    deadline = SystemClock.elapsedRealtime() + timeout;
    note(status);
    h.removeCallbacks(check);
    h.postDelayed(check, 300);
  }

  void powerUp() {
    if (!adapter(m).enable()) {
      finish("Ative o Bluetooth nos ajustes da central");
      return;
    }
    enter(Phase.POWER_UP, 15000, "Ligando Bluetooth da central");
  }

  void waitForLink() {
    enter(Phase.WAIT, 20000, linked ? "Conectado • aguardando Atalhos" : "Aguardando o iPhone");
  }

  void other(String action) {
    if (radio && busy && BluetoothDevice.ACTION_ACL_CONNECTED.equals(action))
      finish("Outro aparelho conectado • pulso cancelado");
  }

  void link(boolean connected) {
    linked = connected;
    if (connected) {
      linkedAt = SystemClock.elapsedRealtime();
      if (!busy && Monitor.on(m)) {
        note("Bluetooth conectado fora do pulso");
        ((Monitor) m).recover();
      } else if (phase == Phase.WAIT) note("Conectado • aguardando Atalhos");
    } else if (phase == Phase.RELEASE && !radio) finish("Pulso concluído • iPhone desconectado");
  }

  final Runnable check = this::step;

  void step() {
    if (!busy || closed) return;
    try {
      BluetoothAdapter b = adapter(m);
      long now = SystemClock.elapsedRealtime();
      if (call()) {
        finish("Áudio em uso • confira o Bluetooth");
        return;
      }
      if (phase == Phase.RESET && b.getState() == BluetoothAdapter.STATE_OFF) {
        linked = false;
        enter(Phase.POWER_UP, 18000, "Aguardando para religar");
        h.removeCallbacks(check);
        h.postDelayed(
            () -> {
              if (busy && phase == Phase.POWER_UP && !closed)
                try {
                  if (call() || !Monitor.on(m)) {
                    finish("Pulso interrompido • confira o Bluetooth");
                    return;
                  }
                  powerUp();
                } catch (Exception e) {
                  finish("Confira o Bluetooth da central");
                }
            },
            2500);
        return;
      }
      if (phase == Phase.POWER_UP && b.isEnabled()) {
        if (!single(m, selected())) {
          finish("Confira os pareamentos • Bluetooth ligado");
          return;
        }
        waitForLink();
        return;
      }
      if (phase == Phase.WAIT && Policy.release(linked, now - linkedAt, now >= deadline)) {
        if (radio
            && (!Monitor.prefs(m).getBoolean("radioConsent", false) || !single(m, selected()))) {
          finish("Pareamentos alterados • Bluetooth ligado");
          return;
        }
        if (!(radio ? b.disable() : Association.command(m, selected(), false))) {
          finish("Confira a desconexão no Bluetooth");
          return;
        }
        received = linked;
        enter(Phase.RELEASE, 12000, "Desconectando Bluetooth");
        return;
      }
      if (phase == Phase.RELEASE && radio && b.getState() == BluetoothAdapter.STATE_OFF) {
        linked = false;
        finish(
            received
                ? "Pulso concluído • Bluetooth desligado"
                : "iPhone não reconectou • Bluetooth desligado");
        return;
      }
      if (now >= deadline && !(phase == Phase.WAIT && linked)) {
        finish("Tempo esgotado • confira o Bluetooth");
        return;
      }
      h.postDelayed(check, 300);
    } catch (Exception e) {
      finish("Verifique o Bluetooth da central");
    }
  }

  boolean received;

  void finish(String message) {
    h.removeCallbacksAndMessages(null);
    busy = false;
    phase = Phase.IDLE;
    note(message);
    if (!Monitor.on(m)) ((Monitor) m).stopSelf();
    else ((Monitor) m).recover();
  }

  void close() {
    closed = true;
    h.removeCallbacksAndMessages(null);
    super.close();
  }
}
