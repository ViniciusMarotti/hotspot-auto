package app.hotspotauto.fyt;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.wifi.*;
import android.os.*;
import android.provider.Settings;
import android.webkit.*;
import android.widget.Toast;
import java.util.*;
import org.json.*;

public final class Main extends Activity {
  WebView view;
  Pulse reader;
  SharedPreferences prefs;
  List<String> ids = new ArrayList<>();
  boolean visible = false;
  String browse = "";

  boolean fytInstalled() {
    try {
      getPackageManager().getPackageInfo("com.syu.ms", 0);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  boolean disabled() {
    try {
      return !getPackageManager().getApplicationInfo("com.syu.ms", 0).enabled;
    } catch (Exception e) {
      return false;
    }
  }

  Map<String, String> pairs() {
    if ("android".equals(browse) || "radio".equals(browse) || "native".equals(browse))
      return AndroidLink.devices(this);
    if ("fyt".equals(browse)) return reader.paired;
    return Collections.emptyMap();
  }

  String diagnostics() {
    return "Hotspot Auto 0.4.0 • Android API "
        + Build.VERSION.SDK_INT
        + " • "
        + Build.MANUFACTURER
        + " "
        + Build.MODEL
        + " • FYT: "
        + Strings.text(
            this,
            reader.remote != null
                ? "ativo"
                : disabled() ? "desativado" : fytInstalled() ? "sem resposta" : "não encontrado")
        + " • Bluetooth: "
        + Strings.text(this, AndroidLink.adapter(this) != null ? "sim" : "não detectado")
        + " • "
        + Strings.text(this, "Modo")
        + ": "
        + prefs.getString("mode", prefs.contains("device") ? "fyt" : "—");
  }

  static String ssid(Context c) {
    try {
      if (c.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
          != PackageManager.PERMISSION_GRANTED) return "";
      WifiManager wifi = (WifiManager) c.getApplicationContext().getSystemService(WIFI_SERVICE);
      String name = wifi.getConnectionInfo().getSSID();
      if (name == null || "<unknown ssid>".equals(name)) return "";
      if (name.startsWith("\"") && name.endsWith("\"") && name.length() > 1)
        return name.substring(1, name.length() - 1);
      return name;
    } catch (Exception e) {
      return "";
    }
  }

  protected void onCreate(Bundle b) {
    super.onCreate(b);
    prefs = Monitor.prefs(this);
    view = new WebView(this);
    setContentView(view);
    view.setBackgroundColor(0xff091319);
    WebSettings s = view.getSettings();
    s.setJavaScriptEnabled(true);
    s.setAllowContentAccess(false);
    s.setAllowFileAccess(false);
    s.setBlockNetworkLoads(true);
    s.setAllowUniversalAccessFromFileURLs(false);
    s.setAllowFileAccessFromFileURLs(false);
    view.setWebViewClient(
        new WebViewClient() {
          public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
            return true;
          }

          public boolean shouldOverrideUrlLoading(WebView v, String url) {
            return true;
          }

          public void onPageFinished(WebView v, String url) {
            publish();
          }
        });
    view.addJavascriptInterface(new Actions(), "Native");
    view.loadUrl("file:///android_asset/index.html");
  }

  protected void onResume() {
    super.onResume();
    visible = true;
    reader = new Pulse(this);
    if (fytInstalled() && !disabled()) reader.bind();
    view.post(refresh);
  }

  protected void onPause() {
    visible = false;
    view.removeCallbacks(refresh);
    if (reader != null) reader.close();
    reader = null;
    super.onPause();
  }

  protected void onDestroy() {
    view.removeJavascriptInterface("Native");
    view.destroy();
    super.onDestroy();
  }

  public void onBackPressed() {
    view.evaluateJavascript(
        "window.goBack ? goBack() : false",
        val -> {
          if (!"true".equals(val)) finish();
        });
  }

  final Runnable refresh =
      new Runnable() {
        public void run() {
          if (visible) {
            publish();
            view.postDelayed(this, 1800);
          }
        }
      };

  void publish() {
    if (reader == null || !visible) return;
    try {
      JSONObject o = new JSONObject();
      o.put("language", Strings.language(this));
      JSONArray devices = new JSONArray();
      Map<String, String> pairs = pairs();
      ids = new ArrayList<>(pairs.keySet());
      Monitor service = Monitor.running;
      if (service != null)
        o.put(
                "remaining",
                Math.max(0, (service.nextPulse - SystemClock.elapsedRealtime() + 999) / 1000))
            .put("busy", service.pulse != null && service.pulse.busy);
      o.put("revision", prefs.getInt("revision", 0))
          .put("mode", prefs.getString("mode", "fyt"))
          .put("browse", browse)
          .put("any", prefs.getBoolean("any", false))
          .put("configured", prefs.contains("device"))
          .put("adapter", AndroidLink.adapter(this) != null)
          .put("btPermission", AndroidLink.permitted(this))
          .put("report", diagnostics());
      o.put("direct", Association.supported(this)).put("disabledFyt", disabled());
      Set<String> allowed =
          "native".equals(browse) ? Association.allowed(this) : Collections.emptySet();
      for (String id : ids)
        devices.put(
            new JSONObject()
                .put("allowed", allowed.contains(id))
                .put("id", id.substring(8))
                .put("name", pairs.get(id)));
      o.put("devices", devices)
          .put("ready", reader.remote != null)
          .put("active", Monitor.on(this))
          .put("permission", checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == 0)
          .put("ssid", ssid(this))
          .put("saved", prefs.getString("ssid", ""))
          .put("phone", prefs.getString("phone", ""))
          .put("pulse", prefs.getString("pulse", "Bluetooth em espera"))
          .put("status", prefs.getString("status", "Aguardando teste"))
          .put("updated", prefs.getLong("updated", 0));
      for (String key : new String[] {"ok", "fail", "drops"}) o.put(key, prefs.getInt(key, 0));
      view.evaluateJavascript(
          "if(window.receive)receive("
              + o.toString().replace("\u2028", "\\u2028").replace("\u2029", "\\u2029")
              + ")",
          null);
    } catch (JSONException ignored) {
    }
  }

  void info(String s) {
    Toast.makeText(this, Strings.text(this, s), Toast.LENGTH_LONG).show();
  }

  void pause() {
    prefs.edit().putBoolean("ativo", false).apply();
    Monitor.watch(this, false);
    if (Monitor.running != null && !Monitor.running.pulse.busy)
      stopService(new Intent(this, Monitor.class));
  }

  class Actions {
    @JavascriptInterface
    public void action(String key, String value) {
      runOnUiThread(
          () -> {
            if (!visible || reader == null) return;
            try {
              switch (key) {
                case "language":
                  Strings.set(Main.this, value);
                  if (Monitor.running != null) Monitor.running.notifyStatus();
                  break;
                case "report":
                  getSystemService(ClipboardManager.class)
                      .setPrimaryClip(ClipData.newPlainText("Hotspot Auto", diagnostics()));
                  info("Diagnóstico copiado.");
                  break;
                case "fytSettings":
                  if (disabled())
                    startActivity(
                        new Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            android.net.Uri.parse("package:com.syu.ms")));
                  break;
                case "associate":
                  if ("native".equals(browse)) {
                    JSONObject choice = new JSONObject(value);
                    String wanted = ids.get(choice.getInt("index"));
                    if (wanted.substring(8).equals(choice.getString("id"))
                        && choice.getString("name").equals(pairs().get(wanted)))
                      Association.ask(Main.this, wanted);
                  }
                  break;
                case "mode":
                  browse = value;
                  break;
                case "btPermission":
                  if (!AndroidLink.permitted(Main.this))
                    requestPermissions(new String[] {AndroidLink.CONNECT}, 2);
                  break;
                case "bt":
                  {
                    if (!"fyt".equals(browse)) {
                      startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
                      break;
                    }
                    Intent launch = getPackageManager().getLaunchIntentForPackage("com.syu.bt");
                    if (launch == null) throw new ActivityNotFoundException();
                    startActivity(launch);
                    break;
                  }
                case "wifi":
                  startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
                  break;
                case "location":
                  startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                  break;
                case "permission":
                  requestPermissions(new String[] {Manifest.permission.ACCESS_FINE_LOCATION}, 1);
                  break;
                case "refresh":
                  if ("fyt".equals(browse)) reader.refresh();
                  break;
                case "save":
                  {
                    if (Monitor.running != null && Monitor.running.pulse.busy) {
                      info("Espere o fim do pulso.");
                      return;
                    }
                    JSONObject data = new JSONObject(value);
                    boolean any = data.getBoolean("any");
                    String name = any ? "" : ssid(Main.this);
                    if (!name.equals(data.getString("ssid"))) {
                      info("Conecte a central à rede escolhida e tente novamente.");
                      return;
                    }
                    String id = "", phone = "";
                    if (!"wifi".equals(browse)) {
                      Map<String, String> available = pairs();
                      id = ids.get(data.getInt("index"));
                      if (!available.containsKey(id)
                          || !id.substring(8).equals(data.getString("id"))
                          || !available.get(id).equals(data.getString("phone"))
                          || ("fyt".equals(browse) && reader.remote == null)) {
                        info("Selecione o telefone novamente.");
                        return;
                      }
                      if ("radio".equals(browse)
                          && (!StandardPulse.single(Main.this, id)
                              || !data.optBoolean("consent", false))) {
                        info("Autorize o uso do rádio com apenas um iPhone pareado.");
                        return;
                      }
                      if ("native".equals(browse) && !Association.allowed(Main.this).contains(id)) {
                        info("Autorize o iPhone no Android.");
                        return;
                      }
                      phone = available.get(id);
                    }
                    if (!browse.equals(data.getString("mode"))
                        || !Policy.valid(browse, any, name, id)) {
                      info("Revise a configuração.");
                      return;
                    }
                    prefs
                        .edit()
                        .clear()
                        .putInt("revision", prefs.getInt("revision", 0) + 1)
                        .putBoolean("radioConsent", "radio".equals(browse))
                        .putString("mode", browse)
                        .putBoolean("any", any)
                        .putString("device", id)
                        .putString("phone", phone)
                        .putString("ssid", name)
                        .putBoolean("ativo", true)
                        .apply();
                    if (Monitor.running != null) Monitor.running.configure();
                    Monitor.start(Main.this);
                    break;
                  }
                case "pause":
                  pause();
                  break;
                case "resume":
                  prefs.edit().putBoolean("ativo", true).apply();
                  Monitor.start(Main.this);
                  break;
                case "test":
                  if (Monitor.on(Main.this))
                    startForegroundService(new Intent(Main.this, Monitor.class).setAction("teste"));
                  break;
                case "reset":
                  if (Monitor.running != null && Monitor.running.pulse.busy) {
                    info("Espere o fim do pulso.");
                    return;
                  }
                  pause();
                  Association.forget(Main.this);
                  prefs.edit().clear().apply();
                  break;
              }
            } catch (ActivityNotFoundException e) {
              info("Abra os ajustes da central e volte ao Hotspot Auto.");
            } catch (Exception e) {
              info("Não foi possível concluir. Confira o pareamento e as permissões.");
            }
            publish();
          });
    }
  }
}
