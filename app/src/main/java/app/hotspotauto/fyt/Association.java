package app.hotspotauto.fyt;

import android.bluetooth.*;
import android.companion.*;
import android.content.*;
import android.os.Build;
import java.util.*;

final class Association {
  static boolean supported(Context c) {
    if (Build.VERSION.SDK_INT < 37 || AndroidLink.adapter(c) == null) return false;
    try {
      // Public API 37, looked up only on devices that expose these public methods.
      BluetoothDevice.class.getMethod("connect");
      BluetoothDevice.class.getMethod("disconnect");
      return c.getPackageManager().hasSystemFeature("android.software.companion_device_setup")
          && c.getSystemService(CompanionDeviceManager.class) != null;
    } catch (Exception e) {
      return false;
    }
  }

  static Set<String> allowed(Context c) {
    Set<String> ids = new HashSet<>();
    if (supported(c))
      try {
        for (String a : c.getSystemService(CompanionDeviceManager.class).getAssociations())
          ids.add(a.replace(":", "").toUpperCase(Locale.ROOT));
      } catch (RuntimeException ignored) {
      }
    return ids;
  }

  static void forget(Context c) {
    if (!supported(c)) return;
    try {
      CompanionDeviceManager manager = c.getSystemService(CompanionDeviceManager.class);
      for (String a : manager.getAssociations()) manager.disassociate(a);
    } catch (RuntimeException e) {
      android.util.Log.w("HotspotAuto", "Confira as associações no Android");
    }
  }

  static void ask(Main c, String id) {
    if (!supported(c) || !AndroidLink.devices(c).containsKey(id)) return;
    BluetoothDevice d = AndroidLink.adapter(c).getRemoteDevice(address(id));
    AssociationRequest request =
        new AssociationRequest.Builder()
            .addDeviceFilter(new BluetoothDeviceFilter.Builder().setAddress(d.getAddress()).build())
            .setSingleDevice(true)
            .build();
    c.getSystemService(CompanionDeviceManager.class)
        .associate(
            request,
            new CompanionDeviceManager.Callback() {
              public void onDeviceFound(IntentSender sender) {
                if (c.isFinishing() || c.isDestroyed()) return;
                try {
                  c.startIntentSenderForResult(sender, 7, null, 0, 0, 0);
                } catch (Exception e) {
                  onFailure("");
                }
              }

              public void onFailure(CharSequence message) {
                c.info("Não foi possível autorizar. Abra o Bluetooth do iPhone e tente novamente.");
              }
            },
            null);
  }

  static String address(String id) {
    return id.replaceAll("(..)(?!$)", "$1:");
  }

  static boolean command(Context c, String id, boolean connect) throws Exception {
    if (!allowed(c).contains(id) || !AndroidLink.devices(c).containsKey(id)) return false;
    BluetoothDevice d = AndroidLink.adapter(c).getRemoteDevice(address(id));
    return Integer.valueOf(0)
        .equals(BluetoothDevice.class.getMethod(connect ? "connect" : "disconnect").invoke(d));
  }
}
