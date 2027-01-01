package es.screenmate.skins;

import android.content.Context;
import java.io.IOException;

/** Lanza Pieles como root por el adb del propio Screenmate. */
final class Root {
    private Root() {}

    private static Adb abrir(Context c) throws Exception {
        Adb a;
        try {
            a = new Adb(c);
        } catch (java.net.ConnectException e) {
            throw new IOException("Turn on USB debugging and Allow rooted debugging in Screenmate's Developer options");
        } catch (java.net.SocketTimeoutException e) {
            throw new IOException("Accept the USB debugging question on Screenmate, with Always allow ticked, and try again");
        }
        if ("root".equals(a.sh("id -un"))) return a;
        a.close();
        throw new IOException("Turn on Allow rooted debugging in Screenmate's Developer options");
    }

    /** En el Screenmate se trabaja como root; en un movil, la propia app habla con la pantalla por la wifi. */
    static boolean enScreenmate() { return android.os.Build.MANUFACTURER.equalsIgnoreCase("Screenmate"); }

    static String pieles(Context c, String orden) throws Exception {
        if (!enScreenmate()) return Movil.pieles(c, orden);
        try (Adb adb = abrir(c)) {
            String r = adb.sh("CLASSPATH=" + c.getPackageCodePath() + " app_process / es.screenmate.skins.Pieles " + orden + " 2>/dev/null");
            int i = r.lastIndexOf("result=");
            if (i < 0) throw new IOException("No answer. Try again");
            if (r.startsWith("error ", i + 7)) throw new IOException(r.substring(i + 13));
            return r.substring(0, i) + r.substring(i + 9).trim();
        }
    }

    static byte[] foto(Context c, String id, boolean noche) throws Exception {
        if (!Piel.valida(id)) throw new IllegalArgumentException(id);
        if (!enScreenmate()) return java.nio.file.Files.readAllBytes(new java.io.File(Movil.carpeta(c), id + (noche ? "-night.jpg" : "-day.jpg")).toPath());
        try (Adb adb = abrir(c)) {
            return java.util.Base64.getMimeDecoder().decode(adb.sh("base64 " + Pieles.COPIA + "/" + id + (noche ? "-night.jpg" : "-day.jpg")));
        }
    }
}
