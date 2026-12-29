package app.hotspotauto.fyt;

final class Policy {
  // Existing 0.1.0 installations only had a FYT profile.
  static String mode(String value) {
    return value == null ? "fyt" : value;
  }

  static boolean release(boolean connected, long elapsed, boolean expired) {
    return connected ? elapsed >= 5000 : expired;
  }

  static boolean single(int count, boolean selected) {
    return count == 1 && selected;
  }

  static boolean pulse(String mode) {
    return "fyt".equals(mode) || "native".equals(mode) || "radio".equals(mode);
  }

  static long at(int count) {
    return 90000L + 300000L * count;
  }

  static boolean retryWifi(
      boolean active, boolean awake, boolean connected, boolean enabled, boolean disconnected) {
    return active && awake && !connected && enabled && disconnected;
  }

  static boolean due(String mode, long elapsed, int count, boolean network) {
    return pulse(mode) && !network && count < 2 && elapsed >= at(count);
  }

  static boolean accepts(boolean any, String saved, String current) {
    return any || (!saved.isEmpty() && saved.equals(current));
  }

  static boolean valid(String mode, boolean any, String ssid, String device) {
    if (!("wifi".equals(mode) || "android".equals(mode) || pulse(mode))) return false;
    if (any != ssid.isEmpty()) return false;
    return "wifi".equals(mode) ? device.isEmpty() : device.matches("[A-F0-9]{12}");
  }
}
