package app.hotspotauto.fyt;

import android.content.Context;
import java.util.Locale;

final class Strings {
  static String language(Context c) {
    String def = Locale.getDefault().getLanguage();
    return c.getSharedPreferences("display", 0)
        .getString("language", ("pt".equals(def) || "es".equals(def)) ? def : "en");
  }

  static void set(Context c, String code) {
    if ("pt".equals(code) || "es".equals(code) || "en".equals(code))
      c.getSharedPreferences("display", 0).edit().putString("language", code).apply();
  }

  static String text(Context c, String key) {
    String lang = language(c);
    if ("pt".equals(lang)) return key;
    boolean en = "en".equals(lang);
    switch (key) {
      case "Toque para consultar ou pausar":
        return en ? "Tap to view or pause" : "Toca para ver o pausar";
      case "Não foi possível autorizar. Abra o Bluetooth do iPhone e tente novamente.":
        return en
            ? "Open Bluetooth on your iPhone and try again."
            : "Abre Bluetooth en el iPhone y vuelve a intentarlo.";
      case "Diagnóstico copiado.":
        return en ? "Diagnostics copied." : "Diagnóstico copiado.";
      case "Espere o fim do pulso.":
        return en ? "Wait for the pulse to finish." : "Espera a que termine el pulso.";
      case "Conecte a central à rede escolhida e tente novamente.":
        return en
            ? "Connect to the selected network and try again."
            : "Conéctate a la red elegida y vuelve a intentarlo.";
      case "Selecione o telefone novamente.":
        return en ? "Select your phone again." : "Vuelve a elegir el teléfono.";
      case "Autorize o uso do rádio com apenas um iPhone pareado.":
        return en
            ? "Allow Bluetooth switching with just one iPhone paired."
            : "Autoriza el control de Bluetooth con un solo iPhone enlazado.";
      case "Autorize o iPhone no Android.":
        return en ? "Authorize your iPhone in Android." : "Autoriza el iPhone en Android.";
      case "Revise a configuração.":
        return en ? "Check your settings." : "Revisa los ajustes.";
      case "Abra os ajustes da central e volte ao Hotspot Auto.":
        return en
            ? "Open the car settings and return to Hotspot Auto."
            : "Abre los ajustes del coche y vuelve a Hotspot Auto.";
      case "Não foi possível concluir. Confira o pareamento e as permissões.":
        return en ? "Check pairing and permissions." : "Revisa el enlace y los permisos.";
      case "ativo":
        return en ? "active" : "activo";
      case "desativado":
        return en ? "disabled" : "desactivado";
      case "sem resposta":
        return en ? "no response" : "sin respuesta";
      case "não encontrado":
        return en ? "not found" : "no encontrado";
      case "sim":
        return en ? "yes" : "sí";
      case "não detectado":
        return en ? "not detected" : "no detectado";
      case "Modo":
        return en ? "Mode" : "Modo";
      case "Dispositivo":
        return en ? "Device" : "Dispositivo";
      default:
        return key;
    }
  }
}
