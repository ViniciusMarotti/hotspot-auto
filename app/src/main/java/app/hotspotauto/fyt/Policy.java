package app.hotspotauto.fyt;

final class Policy {
  // Existing 0.1.0 installations only had a FYT profile.
  static String mode(String value) {
    return value == null ? "fyt" : value;
  }

  static boolean due(String mode, long elapsed, int count, boolean network) {
    return "fyt".equals(mode) && !network && count < 2 && elapsed >= 90000L + 300000L * count;
  }

  static boolean accepts(boolean any, String saved, String current) {
    return any || (!saved.isEmpty() && saved.equals(current));
  }

  static boolean valid(String mode, boolean any, String ssid, String device) {
    if (!("wifi".equals(mode) || "android".equals(mode) || "fyt".equals(mode))) return false;
    if (any != ssid.isEmpty()) return false;
    return "wifi".equals(mode) ? device.isEmpty() : device.matches("[A-F0-9]{12}");
  }
}
