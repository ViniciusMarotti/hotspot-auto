package app.hotspotauto.fyt;

public final class PolicyTest {
  public static void main(String[] args) {
    assert Policy.mode(null).equals("fyt");
    assert Policy.mode("wifi").equals("wifi");
    assert Policy.accepts(true, "", "");
    assert !Policy.accepts(false, "", "");
    assert !Policy.accepts(false, "Rede", "Outra");
    assert Policy.accepts(false, "Rede", "Rede");
    assert Policy.valid("wifi", true, "", "");
    assert Policy.valid("wifi", false, "Rede", "");
    assert !Policy.valid("wifi", false, "", "");
    assert !Policy.valid("wifi", true, "Rede", "");
    assert !Policy.valid("other", false, "Rede", "");
    for (String mode : new String[] {"android", "fyt"}) {
      assert !Policy.valid(mode, false, "Rede", "");
      assert Policy.valid(mode, false, "Rede", "AABBCCDDEEFF");
    }
    for (String mode : new String[] {"android", "wifi", "unknown"})
      assert !Policy.due(mode, 999999, 0, false);
    assert !Policy.due("fyt", 89999, 0, false);
    assert Policy.due("fyt", 90000, 0, false);
    assert !Policy.due("fyt", 90000, 0, true);
    assert !Policy.due("fyt", 389999, 1, false);
    assert Policy.due("fyt", 390000, 1, false);
    assert !Policy.due("fyt", 999999, 2, false);
    for (String mode : new String[] {"native", "radio"}) {
      assert Policy.valid(mode, false, "Rede", "AABBCCDDEEFF");
      assert Policy.due(mode, 90000, 0, false);
      assert !Policy.due(mode, 90000, 0, true);
      assert !Policy.due(mode, 89999, 0, false);
      assert !Policy.due(mode, 999999, 2, false);
    }
    assert !Policy.single(2, true);
    assert !Policy.single(1, false);
    assert !Policy.single(0, false);
    assert Policy.single(1, true);
    assert !Policy.release(true, 4999, true);
    assert Policy.release(true, 5000, false);
    assert !Policy.release(false, 5000, false);
    assert Policy.release(false, 0, true);
    assert Policy.at(0) == 90000;
    assert Policy.at(1) == 390000;
    assert Policy.retryWifi(true, true, false, true, true);
    assert !Policy.retryWifi(true, true, true, true, true);
    assert !Policy.retryWifi(true, true, false, true, false);
    assert !Policy.retryWifi(false, true, false, true, true);
    assert !Policy.retryWifi(true, false, false, true, true);
    assert !Policy.retryWifi(true, true, false, false, true);
    System.out.println("Policy OK");
  }
}
