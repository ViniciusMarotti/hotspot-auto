[English](README.md) · [Português](README.pt-BR.md) · [Español](README.es.md)

# Hotspot Auto

**Reconnect your car to your iPhone hotspot automatically.**

**[↓ Download APK 0.4.0](https://github.com/ViniciusMarotti/hotspot-auto/releases/download/v0.4.0/Hotspot-Auto-0.4.0.apk)**　 ·　 **[▶ Watch the demo · 48 s](https://github.com/ViniciusMarotti/hotspot-auto/releases/download/v0.4.0/Hotspot-Auto-en.mp4)**

[![Hotspot Auto • Marotti](docs/en/welcome.png)](https://github.com/ViniciusMarotti/hotspot-auto/releases/download/v0.4.0/Hotspot-Auto-en.mp4)

When your car loses Wi-Fi, Hotspot Auto asks Android to reconnect. If the network is still missing after 90 seconds, a brief Bluetooth connection can trigger an iPhone automation to turn Personal Hotspot back on. The app then asks the car to disconnect Bluetooth so calls and audio can return to the phone.

## Choose how to reconnect

![Connection options](docs/en/modes.png)

| Choose | When to use it |
| --- | --- |
| **Auto reconnect** | You want the app to trigger the iPhone shortcut again after a drop. **Requires Bluetooth**, a paired iPhone and a compatible head unit. |
| **Keep hands-free** | You want calls and music to stay on the car’s Bluetooth. The shortcut runs when Bluetooth connects. A Wi-Fi drop alone won’t trigger it again. |
| **Wi-Fi only** | You already turn on the hotspot yourself or use an Android phone. Android looks for a saved network without touching Bluetooth. |

## Set up your iPhone

1. Install the APK on an Android 9+ head unit with Wi-Fi and a current WebView. Use **EN**, **PT** or **ES** on the welcome screen or in Settings.
2. Pair the iPhone with the car. Choose **Auto reconnect** and select the phone. For Wi-Fi only, skip to step 5.
3. On iPhone, open **Shortcuts › Automation › + › Bluetooth**. Select the car under **Device**, choose **Is Connected** and **Run Immediately**.
4. Add **Set Personal Hotspot**, set it to **On** and save. Toggle can turn off an active connection.
5. Enable **Settings › Personal Hotspot › Allow Others to Join**. Connect the car to that network, return to Hotspot Auto and choose **Use this network**. **Any Wi-Fi** skips network name access.
6. Select **Start monitoring**. Use **Test pulse** to confirm the shortcut runs and the car returns to Wi-Fi. Car firmware can restrict background startup.

| iPhone automation | Reconnecting |
| --- | --- |
| ![Shortcuts](docs/en/guide.png) | ![Retry countdown](docs/en/recover.png) |

## What happens after a drop?

At startup or wake, the app requests the Bluetooth pulse immediately. During a trip, it waits 90 seconds without Wi-Fi. After a pulse it requests Wi-Fi reconnection right away and again at 5, 15 and 30 seconds if still disconnected. One more pulse is possible five minutes after the first retry. A Wi-Fi connection cancels retries. Android chooses the saved network. The app cannot restore cellular coverage and won’t pulse just because mobile data stopped responding.

## Bluetooth compatibility

No custom ROM is required. The app checks for the factory FYT service first, then individual [Android Bluetooth control](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#connect()) on API 37+ with authorized device association. These methods request disconnection after about four and five seconds respectively. Bluetooth can temporarily take over audio.

If neither is available, some cars allow the app to cycle the **entire Bluetooth adapter**. This requires explicit consent, only one paired iPhone and a car that reconnects on its own. It can interrupt calls and accessories and leaves Bluetooth off. To restore normal use, pause monitoring and turn Bluetooth back on. If the car hides its Bluetooth module, use Wi-Fi only. Detection alone does not guarantee successful reconnection.

## Privacy and development

Pairing details, network name, settings and counters stay on the head unit. Android stores Wi-Fi credentials. Location permission reads the network name, not coordinates. Nearby device permission identifies the paired phone. With the screen on, the app checks connectivity every 30 seconds by opening a TCP connection to 1.1.1.1 or 2606:4700:4700::1111 on port 443. The endpoint sees your IP. The app sends no phone or network names. No analytics, ads or accounts.

Open `preview/index.html` for a local demo with fictional data. To report compatibility, use **Settings › Copy diagnostics** and review the text before [opening an issue](https://github.com/ViniciusMarotti/hotspot-auto/issues/new). [Build and test instructions](DEVELOPMENT.md).

<details><summary>APK · SHA-256</summary>

`161ac6dfdc02d348de6545ceff4dc05f121d1777a720ee78c69914d493c7c5bd`

</details>

Marotti · [MIT](LICENSE)