# Development

Use JDK 17, Android SDK 35, Gradle 8.9 and Android Gradle Plugin 8.7.3. The minimum API is 28. Target 28 retains legacy Wi-Fi reconnection behavior for sideloaded builds. Distribution is outside Google Play. The package ID remains `app.hotspotauto.fyt` for existing installations. Signing keys are private and excluded from this project.

```sh
gradle :app:assembleDebug
node tests/ui.cjs
javac -d build/tests app/src/main/java/app/hotspotauto/fyt/Policy.java tests/PolicyTest.java
java -ea -cp build/tests app.hotspotauto.fyt.PolicyTest
```

The UI tests use Node 18+ without external packages. The browser preview uses fictional data. Try `preview/index.html#en-modes`, `#pt-guide` or `#es-recover`. The Android app stores the language separately from network settings. UI copy lives in `languages.js` and Android notifications and messages in `Strings.java`.

## Hardware checks

The FYT driver expects the factory `com.syu.ms.toolkit` service and a compatible Bluetooth module 2. The independent Android path uses public API 37 connection methods with Companion Device Manager authorization. Keep whole-adapter control opt-in. Never run a pulse with another paired device in whole-adapter mode. Exercise startup, wake, Wi-Fi loss and recovery, permission denial, re-pairing, calls and pause on hardware. The UI and policy tests do not validate hardware compatibility.

Hotspot Auto is independent of Apple and FYT.