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
    reader.bind();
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
      JSONArray devices = new JSONArray();
      ids = new ArrayList<>(reader.paired.keySet());
      for (String id : ids)
        devices.put(new JSONObject().put("id", id.substring(8)).put("name", reader.paired.get(id)));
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
    Toast.makeText(this, s, Toast.LENGTH_LONG).show();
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
                case "bt":
                  {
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
                  reader.refresh();
                  break;
                case "save":
                  {
                    if (Monitor.running != null && Monitor.running.pulse.busy) {
                      info("Espere o fim do pulso.");
                      return;
                    }
                    JSONObject data = new JSONObject(value);
                    String name = ssid(Main.this);
                    if (name.isEmpty() || !name.equals(data.getString("ssid"))) {
                      info("Conecte a central à rede escolhida e tente novamente.");
                      return;
                    }
                    String id = ids.get(data.getInt("index"));
                    if (!reader.paired.containsKey(id)
                        || !id.substring(8).equals(data.getString("id"))
                        || !reader.paired.get(id).equals(data.getString("phone"))) {
                      info("Selecione o telefone novamente.");
                      return;
                    }
                    prefs
                        .edit()
                        .clear()
                        .putString("device", id)
                        .putString("phone", reader.paired.get(id))
                        .putString("ssid", name)
                        .putBoolean("ativo", true)
                        .apply();
                    if (Monitor.running != null) {
                      Monitor.running.pulse.cancelStart();
                      Monitor.running.pulse.target = "";
                      Monitor.running.pulse.refresh();
                    }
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
