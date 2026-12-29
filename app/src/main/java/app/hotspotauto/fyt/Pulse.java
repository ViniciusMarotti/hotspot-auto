package app.hotspotauto.fyt;

import android.content.*;
import android.os.*;
import android.util.Log;
import java.util.*;

class Pulse implements ServiceConnection {
  final Context m;
  final boolean preview;
  boolean closed;
  final Map<String, String> paired = new LinkedHashMap<>();

  String selected() {
    return Monitor.prefs(m).getString("device", "");
  }

  void refresh() {
    if (remote != null)
      try {
        cmd(5, new int[] {0}, null);
      } catch (Exception ignored) {
      }
  }

  void updateList(String[] list) {
    paired.clear();
    if (list != null)
      for (int i = 0; i < list.length; i++) {
        String id = clean(list[i]);
        if (!id.matches("[A-F0-9]{12}")) continue;
        int j = i % 2 == 0 ? i + 1 : i - 1;
        String label = j >= 0 && j < list.length ? list[j] : "";
        if (label == null || label.trim().isEmpty() || clean(label).matches("[A-F0-9]{12}"))
          label = "Dispositivo";
        paired.put(id, label);
      }
    target = paired.containsKey(selected()) ? selected() : "";
  }

  final Handler h = new Handler(Looper.getMainLooper());
  static final String MOD = "com.syu.ipc.IRemoteModule", CB = "com.syu.ipc.IModuleCallback";
  IBinder remote;
  int state = -1, av = -1;
  String address = "", target = "";

  void log(String s) {
    Log.i("HotspotAutoFYT", s);
  }

  Pulse(Context c) {
    m = c;
    preview = c instanceof Main;
  }

  void bind() {
    try {
      log(
          "FYT "
              + m.bindService(
                  new Intent("com.syu.ms.toolkit")
                      .setComponent(new ComponentName("com.syu.ms", "app.ToolkitService")),
                  this,
                  Context.BIND_AUTO_CREATE));
    } catch (Exception e) {
      log("Falha ao iniciar FYT");
    }
  }

  final Binder cb =
      new Binder() {
        protected boolean onTransact(int op, Parcel p, Parcel r, int flags) throws RemoteException {
          if (op == INTERFACE_TRANSACTION) {
            if (r != null) r.writeString(CB);
            return true;
          }
          if (op != 1) return false;
          p.enforceInterface(CB);
          int id = p.readInt();
          int[] a = p.createIntArray();
          p.createFloatArray();
          String[] b = p.createStringArray();
          h.post(() -> data(id, a, b));
          if (r != null) r.writeNoException();
          return true;
        }
      };

  void data(int id, int[] a, String[] b) {
    if (closed) return;
    int val = a != null && a.length > 0 ? a[0] : -1;
    if (id == 9) state = val;
    if (id == 34) av = val;
    if (id == 6) address = b != null && b.length > 0 ? clean(b[0]) : "";
    if (id == 5) updateList(b);
    if (preview) return;
    if (id == 6 || id == 9 || id == 34) observe();
  }

  long lastLinked = -60000L;

  void observe() {
    if (preview || busy || remote == null || !Monitor.on(m) || state != 2 || !match(address))
      return;
    h.removeCallbacks(starter);
    busy = true;
    since = linked = lastLinked = SystemClock.elapsedRealtime();
    cuts = 0;
    note("iPhone conectado pela FYT • aguardando Atalhos");
    h.postDelayed(check, 250);
  }

  String clean(String s) {
    return s == null ? "" : s.replace(":", "").toUpperCase(Locale.ROOT);
  }

  boolean match(String s) {
    return !selected().isEmpty() && selected().equals(clean(s));
  }

  public void onServiceConnected(ComponentName name, IBinder t) {
    Parcel p = Parcel.obtain(), r = Parcel.obtain();
    try {
      if (!"com.syu.ipc.IRemoteToolkit".equals(t.getInterfaceDescriptor())) {
        log("interface diferente");
        return;
      }
      p.writeInterfaceToken(t.getInterfaceDescriptor());
      p.writeInt(2);
      t.transact(1, p, r, 0);
      r.readException();
      IBinder x = r.readStrongBinder();
      if (x == null || !MOD.equals(x.getInterfaceDescriptor())) {
        log("módulo ausente");
        return;
      }
      remote = x;
      log("módulo conectado");
      for (int id : new int[] {9, 6, 34, 5}) sub(id, true);
      cmd(5, new int[] {0}, null);
    } catch (Exception e) {
      log("FYT indisponível");
    } finally {
      p.recycle();
      r.recycle();
    }
  }

  void sub(int id, boolean add) throws Exception {
    Parcel p = Parcel.obtain(), r = Parcel.obtain();
    try {
      p.writeInterfaceToken(MOD);
      p.writeStrongBinder(cb);
      p.writeInt(id);
      if (add) p.writeInt(1);
      remote.transact(add ? 3 : 4, p, r, 0);
      r.readException();
    } finally {
      p.recycle();
      r.recycle();
    }
  }

  public void onServiceDisconnected(ComponentName n) {
    remote = null;
    state = av = -1;
    address = target = "";
  }

  // A pulse can also start when the FYT firmware connects the selected phone on its own.
  boolean busy = false;
  long since, linked;
  int cuts;

  // FYT module 2: 5 lists pairs, 24 connects one address, 13 releases the current phone.
  void cmd(int code, int[] a, String[] b) throws Exception {
    Parcel p = Parcel.obtain();
    try {
      p.writeInterfaceToken(MOD);
      p.writeInt(code);
      p.writeIntArray(a);
      p.writeFloatArray(null);
      p.writeStringArray(b);
      if (preview && code != 5) throw new IllegalStateException();
      if (!remote.transact(1, p, null, IBinder.FLAG_ONEWAY)) throw new RemoteException();
    } finally {
      p.recycle();
    }
  }

  boolean inCall() {
    int mode = m.getSystemService(android.media.AudioManager.class).getMode();
    return state >= 3 || mode == 2 || mode == 3 || mode == 1;
  }

  void note(String s) {
    Monitor.prefs(m).edit().putString("pulse", s).apply();
  }

  boolean startedThisBoot = false;
  long lastStart = -100000L, deadline;
  final Runnable starter = this::startWhenReady;

  void cancelStart() {
    h.removeCallbacks(starter);
    lastStart = -100000L;
  }

  void ignition(String reason) {
    long now = SystemClock.elapsedRealtime();
    if (now - lastStart < 30000) return;
    if (now - lastLinked < 12000 && state == 0) {
      log("Pulso recente • sem duplicar");
      return;
    }
    if (remote != null && target.isEmpty())
      try {
        cmd(5, new int[] {0}, null);
      } catch (Exception ignored) {
      }
    startedThisBoot = true;
    lastStart = now;
    deadline = now + 45000;
    log("Partida " + reason);
    h.removeCallbacks(starter);
    startWhenReady();
  }

  void startWhenReady() {
    if (!Monitor.on(m) || busy) return;
    if (SystemClock.elapsedRealtime() >= deadline) {
      note("Partida • FYT ou iPhone indisponível");
      return;
    }
    if (!m.getSystemService(PowerManager.class).isInteractive()
        || remote == null
        || target.isEmpty()
        || state < 0
        || av < 0
        || inCall()
        || state == 1) {
      h.postDelayed(starter, 500);
      return;
    }
    if (state == 2 && match(address)) {
      observe();
      return;
    }
    if (state != 0 || av != 0) {
      h.postDelayed(starter, 500);
      return;
    }
    begin(true);
  }

  void request(boolean test) {
    if (test) refresh();
    h.postDelayed(() -> begin(test), test ? 600 : 0);
  }

  void begin(boolean test) {
    if (preview
        || !Monitor.on(m)
        || !m.getSystemService(PowerManager.class).isInteractive()
        || busy) return;
    if (!match(target) || remote == null || target.isEmpty() || state != 0 || av != 0 || inCall()) {
      note("Bluetooth ocupado ou iPhone indisponível");
      return;
    }
    if (!test && ((Monitor) m).hasNetwork()) return;
    try {
      busy = true;
      since = SystemClock.elapsedRealtime();
      linked = 0;
      cuts = 0;
      cmd(24, null, new String[] {target});
      note("Conectando ao iPhone");
      h.postDelayed(check, 300);
    } catch (Exception e) {
      busy = false;
      note("Falha de conexão");
    }
  }

  final Runnable check = this::step;

  void step() {
    if (!busy) return;
    long now = SystemClock.elapsedRealtime();
    if (remote == null) {
      finish("Serviço FYT indisponível");
      return;
    }
    if (state >= 3 || inCall()) {
      if (!Monitor.prefs(m).getString("pulse", "").equals("Aguardando fim da chamada"))
        note("Aguardando fim da chamada");
      h.postDelayed(check, 3000);
      return;
    }
    if (!address.isEmpty() && !match(address)) {
      finish("Outro telefone conectado");
      return;
    }
    if (state == 2 && match(address) && linked == 0) {
      linked = lastLinked = now;
      note("Conectado • aguardando Atalhos");
    }
    if (state == 0 && av == 0 && (linked != 0 || cuts > 0 || now - since > 16000)) {
      finish(linked != 0 ? "Pulso concluído • Bluetooth desconectado" : "Sem resposta do iPhone");
      return;
    }
    if ((linked != 0 && now - linked >= 4000) || (linked == 0 && now - since >= 16000)) {
      if (address.isEmpty()) {
        if (now - since > 22000) {
          finish("Telefone sem identificação");
          return;
        }
        h.postDelayed(check, 500);
        return;
      }
      if (cuts >= 3) {
        finish("Confira o Bluetooth na central");
        return;
      }
      try {
        cmd(13, new int[] {1}, null);
        cuts++;
        note("Desconectando Bluetooth");
      } catch (Exception e) {
        cuts++;
      }
      h.postDelayed(check, 1400);
      return;
    }
    h.postDelayed(check, 250);
  }

  void finish(String s) {
    busy = false;
    note(s);
    if (!Monitor.on(m)) ((Monitor) m).stopSelf();
    else if (linked > 0) ((Monitor) m).recover();
  }

  void close() {
    closed = true;
    try {
      if (remote != null) for (int id : new int[] {9, 6, 34, 5}) sub(id, false);
    } catch (Exception e) {
    }
    try {
      m.unbindService(this);
    } catch (Exception e) {
    }
    h.removeCallbacksAndMessages(null);
  }
}
