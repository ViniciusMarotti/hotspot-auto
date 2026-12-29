[English](README.md) · [Português](README.pt-BR.md) · [Español](README.es.md)

# Hotspot Auto

**Reconecta el coche al punto de acceso del iPhone automáticamente.**

**[↓ Descargar APK 0.4.0](https://github.com/ViniciusMarotti/hotspot-auto/releases/download/v0.4.0/Hotspot-Auto-0.4.0.apk)**　 ·　 **[▶ Ver demostración · 48 s](https://github.com/ViniciusMarotti/hotspot-auto/releases/download/v0.4.0/Hotspot-Auto-es.mp4)**

[![Hotspot Auto • Marotti](docs/es/welcome.png)](https://github.com/ViniciusMarotti/hotspot-auto/releases/download/v0.4.0/Hotspot-Auto-es.mp4)

Si se pierde el Wi-Fi, Hotspot Auto pide a Android que vuelva a la red. Tras 90 segundos sin Wi-Fi, una conexión breve por Bluetooth puede ejecutar una automatización del iPhone para reactivar el punto de acceso. Después, la app solicita la desconexión Bluetooth para devolver el audio y las llamadas al teléfono.

## Elige cómo volver a conectarte

![Opciones de conexión](docs/es/modes.png)

| Opción | Cuándo usarla |
| --- | --- |
| **Reconexión automática** | Quieres ejecutar el atajo después de perder el Wi-Fi. **Requiere Bluetooth**, un iPhone enlazado y un equipo compatible. |
| **Usar manos libres** | Quieres mantener las llamadas y la música en el coche. El atajo se ejecuta al conectar Bluetooth. Perder el Wi-Fi no basta para repetirlo. |
| **Solo Wi-Fi** | Activas el punto de acceso manualmente o usas un móvil Android. El coche busca una red guardada sin usar Bluetooth. |

## Configuración

1. Instala el APK en un equipo Android 9 o superior con Wi-Fi y WebView actualizado. Elige **ES**, **EN** o **PT** en la pantalla inicial o en Ajustes.
2. Enlaza el iPhone con el coche. Elige **Reconexión automática** y selecciona el teléfono. Para Solo Wi-Fi, pasa al paso 5.
3. Abre **Atajos › Automatización › + › Bluetooth** en el iPhone. En **Dispositivo**, elige el coche. Selecciona **Se conecte** y **Ejecutar inmediatamente**.
4. Busca la acción del **punto de acceso personal**, elige **Activar** y guarda. Alternar puede desactivar una conexión existente.
5. Abre **Ajustes › Punto de acceso personal › Permitir a otros conectarse**. Conecta el coche a esa red, vuelve a la app y pulsa **Usar esta red**. **Cualquier Wi-Fi** permite omitir la lectura del nombre.
6. Pulsa **Activar monitor**. Usa **Probar pulso** para comprobar que se ejecuta el atajo y vuelve el Wi-Fi. Algunos equipos restringen el inicio en segundo plano.

| Automatización del iPhone | Reconexión |
| --- | --- |
| ![Atajos](docs/es/guide.png) | ![Cuenta atrás](docs/es/recover.png) |

## Cuando se pierde el Wi-Fi

Al arrancar o reanudar, la app intenta el pulso Bluetooth de inmediato. Durante el trayecto espera 90 segundos sin Wi-Fi. Tras el pulso solicita la reconexión de inmediato y a los 5, 15 y 30 segundos si sigue desconectada. Puede repetir el pulso cinco minutos después. Al conectar a una red cancela los intentos. Android elige la red guardada. La app no recupera la cobertura móvil ni activa el pulso si solo fallan los datos móviles.

## Compatibilidad Bluetooth

No hace falta cambiar la ROM. La app busca primero el servicio FYT de fábrica y después el [control individual de Android](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#connect()) en API 37 o superior con asociación autorizada. Estos métodos solicitan la desconexión tras unos cuatro y cinco segundos, respectivamente. El audio puede cambiar de salida durante el pulso.

Algunos equipos permiten apagar y encender **todo el Bluetooth del coche**. Esta opción exige autorización explícita, un único iPhone enlazado y reconexión automática del equipo. Puede interrumpir llamadas y accesorios y deja el Bluetooth apagado. Para volver al uso normal, pausa el monitor y activa Bluetooth. Si Android no detecta el módulo, usa Solo Wi-Fi. La detección no garantiza que el coche acepte los comandos.

## Privacidad y desarrollo

El identificador del teléfono, la red, los ajustes y los contadores permanecen en el equipo. Android guarda la contraseña. El permiso de ubicación permite leer el nombre de la red sin consultar coordenadas. Dispositivos cercanos identifica el teléfono enlazado. Con la pantalla encendida, la app abre una conexión TCP cada 30 segundos a 1.1.1.1 o 2606:4700:4700::1111 por el puerto 443. El destino ve tu IP. La app no envía nombres de redes ni de teléfonos. Sin cuentas, anuncios ni analítica.

Abre `preview/index.html` para explorar la app con datos ficticios. Usa **Ajustes › Copiar diagnóstico** y revisa el texto antes de [informar de un problema](https://github.com/ViniciusMarotti/hotspot-auto/issues/new). [Compilación y pruebas](DEVELOPMENT.md).

<details><summary>APK · SHA-256</summary>

`161ac6dfdc02d348de6545ceff4dc05f121d1777a720ee78c69914d493c7c5bd`

</details>

Marotti · [MIT](LICENSE)