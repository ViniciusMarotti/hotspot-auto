package app.hotspotauto.fyt;

import android.bluetooth.*;
import android.content.*;
import android.os.*;
import java.util.*;

abstract class Driver {
  final Context m;
  boolean busy, startedThisBoot;

  Driver(Context c) {
    m = c;
  }

  static Driver create(Monitor m) {
    String mode = Policy.mode(Monitor.prefs(m).getString("mode", null));
    if ("fyt".equals(mode)) return new Pulse(m);
    if ("native".equals(mode) || "radio".equals(mode))
      return new StandardPulse(m, "radio".equals(mode));
    if ("android".equals(mode)) return new AndroidLink(m);
    return new WifiOnly(m);
  }

  String selected() {
    return Monitor.prefs(m).getString("device", "");
  }

  void note(String s) {
    Monitor.prefs(m).edit().putString("pulse", s).apply();
  }

  void bind() {}

  void close() {}

  void cancelStart() {}

  void ignition(String reason) {
    startedThisBoot = true;
    ((Monitor) m).testWifi();
  }

  void request(boolean test) {
    if (test) ((Monitor) m).testWifi();
  }
}

final class WifiOnly extends Driver {
  WifiOnly(Monitor m) {
    super(m);
  }
}

class AndroidLink extends Driver {
  static final String CONNECT = "android.permission.BLUETOOTH_CONNECT";

  static boolean permitted(Context c) {
    return Build.VERSION.SDK_INT < 31 || c.checkSelfPermission(CONNECT) == 0;
  }

  static BluetoothAdapter adapter(Context c) {
    try {
      BluetoothManager b = c.getSystemService(BluetoothManager.class);
      return b == null ? null : b.getAdapter();
    } catch (RuntimeException e) {
      return null;
    }
  }

  static String id(BluetoothDevice d) {
    return d.getAddress().replace(":", "").toUpperCase(Locale.ROOT);
  }

  static Map<String, String> devices(Context c) {
    Map<String, String> result = new TreeMap<>();
    BluetoothAdapter b = adapter(c);
    if (b != null && permitted(c))
      try {
        for (BluetoothDevice d : b.getBondedDevices()) {
          String name = d.getName();
          result.put(id(d), name == null || name.trim().isEmpty() ? "Dispositivo" : name);
        }
      } catch (RuntimeException e) {
        result.clear();
      }
    return result;
  }

  AndroidLink(Monitor m) {
    super(m);
  }

  boolean registered;
  final BroadcastReceiver receiver =
      new BroadcastReceiver() {
        public void onReceive(Context c, Intent i) {
          if ((!busy && !Monitor.on(m)) || !permitted(m)) return;
          try {
            BluetoothDevice d = i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            if (d == null) return;
            if (!selected().equals(id(d))) {
              other(i.getAction());
              return;
            }
            link(BluetoothDevice.ACTION_ACL_CONNECTED.equals(i.getAction()));
          } catch (RuntimeException e) {
            note("Verifique a permissão Bluetooth");
          }
        }
      };

  void other(String action) {}

  void link(boolean connected) {
    if (connected) {
      note("Bluetooth conectado • verificando Wi-Fi");
      ((Monitor) m).recover();
    } else note("Bluetooth desconectado • aguardando a central");
  }

  void bind() {
    if (!permitted(m)) {
      note("Sem permissão Bluetooth • somente Wi-Fi");
      return;
    }
    IntentFilter f = new IntentFilter(BluetoothDevice.ACTION_ACL_CONNECTED);
    f.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);
    try {
      m.registerReceiver(receiver, f);
      registered = true;
      note("Aguardando conexão do Android");
    } catch (RuntimeException e) {
      note("Bluetooth indisponível • somente Wi-Fi");
    }
  }

  void close() {
    if (registered) m.unregisterReceiver(receiver);
  }
}
