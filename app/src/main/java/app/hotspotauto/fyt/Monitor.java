package app.hotspotauto.fyt;

import android.app.*;
import android.content.*;
import android.net.*;
import android.net.wifi.*;
import android.os.*;
import android.widget.*;
import java.net.*;
import java.util.concurrent.*;

public class Monitor extends Service {
  volatile Driver pulse;
  volatile long nextPulse;
  volatile int recoveryId;
  final ConnectivityManager.NetworkCallback wifiEvents =
      new ConnectivityManager.NetworkCallback() {
        public void onLost(Network network) {
          if (!pool.isShutdown())
            pool.execute(
                () -> {
                  if (!hasNetwork()) check();
                });
        }

        public void onAvailable(Network network) {
          recoveryId++;
          nextPulse = 0;
          if (!pool.isShutdown()) {
            pool.execute(() -> resetLoss());
            pool.schedule(Monitor.this::check, 2, TimeUnit.SECONDS);
          }
        }
      };

  void observeWifi() {
    try {
      getSystemService(ConnectivityManager.class)
          .registerNetworkCallback(
              new NetworkRequest.Builder()
                  .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                  .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
                  .build(),
              wifiEvents,
              new Handler(Looper.getMainLooper()));
    } catch (RuntimeException ignored) {
    }
  }

  void resetLoss() {
    lost = -1;
    nextPulse = 0;
    attempts = missing = tries = 0;
  }

  void configure() {
    watch(this, on(this));
    if (pulse != null) pulse.close();
    pulse = Driver.create(this);
    pulse.bind();
    pool.execute(
        () -> {
          prior = false;
          resetLoss();
          ok = fail = drops = 0;
          check();
        });
  }

  void testWifi() {
    pool.execute(
        () -> {
          tries = 0;
          check();
        });
  }

  void check() {
    try {
      tick();
    } catch (Exception e) {
      show(e.getClass().getSimpleName());
    }
  }

  static Monitor running;

  static SharedPreferences prefs(Context c) {
    return c.getSharedPreferences("wifi", 0);
  }

  static boolean on(Context c) {
    return prefs(c).getBoolean("ativo", false)
        && prefs(c).contains("device")
        && prefs(c).contains("ssid");
  }

  static void start(Context c) {
    if (on(c)) c.startForegroundService(new Intent(c, Monitor.class));
  }

  static void watch(Context c, boolean enabled) {
    AlarmManager a = c.getSystemService(AlarmManager.class);
    PendingIntent p =
        PendingIntent.getBroadcast(
            c,
            4,
            new Intent(c, Boot.class).setAction("app.hotspotauto.fyt.REVIEW"),
            PendingIntent.FLAG_IMMUTABLE);
    if (enabled)
      a.setInexactRepeating(
          AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + 120000, 120000, p);
    else a.cancel(p);
  }

  public static class Boot extends BroadcastReceiver {
    public void onReceive(Context c, Intent i) {
      android.util.Log.i("HotspotAuto", "Recebido " + i.getAction());
      if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) && on(c)) {
        c.startForegroundService(new Intent(c, Monitor.class).setAction(i.getAction()));
        return;
      }
      if (!"app.hotspotauto.fyt.REVIEW".equals(i.getAction())
          || c.getSystemService(PowerManager.class).isInteractive()) start(c);
    }
  }

  public IBinder onBind(Intent i) {
    return null;
  }

  ScheduledExecutorService pool = Executors.newSingleThreadScheduledExecutor();
  boolean prior = false;
  static final String ACC = "com.fyt.boot.ACCON", OFF = "com.fyt.boot.ACCOFF";

  int boot() {
    return android.provider.Settings.Global.getInt(getContentResolver(), "boot_count", -1);
  }

  boolean off;

  void ignition(String why) {
    if (!on(this)) return;
    if (!pool.isShutdown())
      pool.execute(
          () -> {
            resetLoss();
          });
    int id = boot();
    if (id >= 0) prefs(this).edit().putInt("boot", id).apply();
    pulse.ignition(why);
  }

  final BroadcastReceiver wake =
      new BroadcastReceiver() {
        public void onReceive(Context c, Intent i) {
          String a = i.getAction();
          if (OFF.equals(a)
              || "local.action.accoff".equals(a)
              || Intent.ACTION_SCREEN_OFF.equals(a)) {
            off = true;
            recoveryId++;
            nextPulse = 0;
            prefs(c).edit().putBoolean("off", true).apply();
            pulse.cancelStart();
            return;
          }
          if (ACC.equals(a) || "local.action.accon".equals(a) || off) {
            off = false;
            prefs(c).edit().putBoolean("off", false).apply();
            ignition(a);
          }
        }
      };
  long lost = -1;
  int attempts = 0;
  int missing = 0, tries = 0, ok = 0, fail = 0, drops = 0;

  void notifyStatus() {
    startForeground(
        1,
        new Notification.Builder(this, "wifi")
            .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
            .setContentTitle("Hotspot Auto")
            .setContentText(Strings.text(this, "Toque para consultar ou pausar"))
            .setContentIntent(
                PendingIntent.getActivity(
                    this, 0, new Intent(this, Main.class), PendingIntent.FLAG_IMMUTABLE))
            .build());
  }

  public void onCreate() {
    super.onCreate();
    NotificationManager nm = getSystemService(NotificationManager.class);
    nm.createNotificationChannel(
        new NotificationChannel("wifi", "Hotspot Auto", NotificationManager.IMPORTANCE_LOW));
    notifyStatus();
    IntentFilter f = new IntentFilter(Intent.ACTION_SCREEN_ON);
    f.addAction(Intent.ACTION_SCREEN_OFF);
    f.addAction(ACC);
    f.addAction(OFF);
    f.addAction("local.action.accon");
    f.addAction("local.action.accoff");
    running = this;
    observeWifi();
    registerReceiver(wake, f);
    prefs(this).edit().remove("updated").remove("status").apply();
    configure();
    int b = boot();
    int prev = prefs(this).getInt("boot", b);
    off = prefs(this).getBoolean("off", false);
    if (b >= 0) prefs(this).edit().putInt("boot", b).apply();
    if ((b >= 0 && b != prev) || (off && getSystemService(PowerManager.class).isInteractive())) {
      off = false;
      prefs(this).edit().putBoolean("off", false).apply();
      ignition("retomada");
    }
    android.util.Log.i("HotspotAuto", "Monitor iniciado");
    pool.scheduleWithFixedDelay(this::check, 30, 30, TimeUnit.SECONDS);
  }

  public int onStartCommand(Intent i, int flags, int id) {
    if (!on(this)) {
      if (!pulse.busy) stopSelf();
    } else if (i != null && Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) {
      if (!pulse.startedThisBoot) ignition("boot");
    } else if (i != null && "teste".equals(i.getAction())) {
      pulse.request(true);
    }
    return START_STICKY;
  }

  public void onDestroy() {
    running = null;
    try {
      getSystemService(ConnectivityManager.class).unregisterNetworkCallback(wifiEvents);
    } catch (RuntimeException ignored) {
    }
    unregisterReceiver(wake);
    if (pulse != null) pulse.close();
    pool.shutdownNow();
    super.onDestroy();
  }

  void show(String s) {
    prefs(this)
        .edit()
        .putString("status", s)
        .putLong("updated", System.currentTimeMillis())
        .putInt("ok", ok)
        .putInt("fail", fail)
        .putInt("drops", drops)
        .apply();
  }

  void recover() {
    if (pool.isShutdown()) return;
    final int cycle = ++recoveryId;
    final Driver driver = pulse;
    for (int seconds : new int[] {0, 5, 15, 30})
      pool.schedule(
          () -> {
            if (driver != pulse || cycle != recoveryId) return;
            try {
              WifiManager w = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
              if (Policy.retryWifi(
                  on(this),
                  getSystemService(PowerManager.class).isInteractive(),
                  hasNetwork(),
                  w.isWifiEnabled(),
                  w.getConnectionInfo().getSupplicantState() == SupplicantState.DISCONNECTED)) {
                show(w.reconnect() ? "Buscando o Wi-Fi do celular" : "Reconexão indisponível");
              }
            } catch (RuntimeException ignored) {
            }
          },
          seconds,
          TimeUnit.SECONDS);
  }

  boolean hasNetwork() {
    ConnectivityManager cm = getSystemService(ConnectivityManager.class);
    for (Network n : cm.getAllNetworks()) {
      NetworkCapabilities c = cm.getNetworkCapabilities(n);
      if (c != null && c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return true;
    }
    return false;
  }

  void tick() throws Exception {
    if (!on(this) || !getSystemService(PowerManager.class).isInteractive()) return;
    ConnectivityManager cm = getSystemService(ConnectivityManager.class);
    WifiManager wm = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
    if (!wm.isWifiEnabled()) {
      resetLoss();
      prior = false;
      show("Wi-Fi desligado");
      return;
    }
    for (Network n : cm.getAllNetworks()) {
      NetworkCapabilities caps = cm.getNetworkCapabilities(n);
      if (caps == null
          || !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
          || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)) continue;
      LinkProperties lp = cm.getLinkProperties(n);
      if (lp == null) continue;
      for (RouteInfo r : lp.getRoutes())
        if (r.isDefaultRoute() && r.getGateway() != null) {
          resetLoss();
          prior =
              Policy.accepts(
                  prefs(this).getBoolean("any", false),
                  prefs(this).getString("ssid", ""),
                  Main.ssid(this));
          if (!prior) {
            show(Main.ssid(this).isEmpty() ? "Rede não identificada" : "Outra rede conectada");
            return;
          }
          try (Socket s = n.getSocketFactory().createSocket()) {
            s.connect(
                new InetSocketAddress(
                    lp.getRoutes().stream()
                            .anyMatch(
                                route ->
                                    route.isDefaultRoute()
                                        && route.getGateway() instanceof Inet4Address)
                        ? "1.1.1.1"
                        : "2606:4700:4700::1111",
                    443),
                3000);
            ok++;
            show("Wi-Fi conectado • internet respondeu");
          } catch (java.io.IOException e) {
            fail++;
            show("Wi-Fi conectado • teste sem resposta");
          }
          return;
        }
    }
    if (hasNetwork()) {
      resetLoss();
      show("Wi-Fi obtendo endereço");
      return;
    }
    long now = SystemClock.elapsedRealtime();
    if (lost < 0) lost = now;
    if (missing++ == 0 && prior) drops++;
    Driver current = pulse;
    String mode = prefs(this).getString("mode", "fyt");
    if (Policy.due(mode, now - lost, attempts, hasNetwork())) {
      attempts++;
      current.request(false);
    }
    long due = Policy.pulse(mode) && attempts < 2 ? lost + Policy.at(attempts) : 0;
    if (due != nextPulse) {
      nextPulse = due;
      if (due > 0)
        pool.schedule(
            () -> {
              if (nextPulse == due && current == pulse) check();
            },
            Math.max(1, due - now),
            TimeUnit.MILLISECONDS);
    }
    if (!hasNetwork()
        && (tries < 4 ? missing % 2 == 1 : missing % 10 == 0)
        && wm.getConnectionInfo().getSupplicantState() == SupplicantState.DISCONNECTED) {
      tries++;
      show(wm.reconnect() ? "Reconexão solicitada" : "Reconexão indisponível");
    } else show("Aguardando conexão Wi-Fi");
  }
}
