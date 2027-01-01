package es.screenmate.skins;

import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Lee señales del coche que da Screenmate. Solo lee, y solo dos: la marcha y la velocidad, para no tocar la pantalla en movimiento. */
@android.annotation.TargetApi(34) // solo se usa en el Screenmate
final class Coche {
    static final String MARCHA = "DI_gear";
    static final String[] VELOCIDADES = {"DI_vehicleSpeed", "DI_uiSpeed"}; // km/h
    private static final String SERVICIO = "android.hardware.automotive.vehicle.IVehicle/default";

    private Coche() {}

    /** Hay que leer siempre la respuesta entera: si se corta a medias, el servicio del coche se cae. */
    static String senal(String nombre) throws Exception {
        IBinder b = (IBinder) Class.forName("android.os.ServiceManager").getMethod("getService", String.class).invoke(null, SERVICIO);
        if (b == null) throw new IllegalStateException("Screenmate is not providing the car signals");
        ParcelFileDescriptor[] p = ParcelFileDescriptor.createPipe();
        String todo;
        try (InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(p[0])) {
            try (ParcelFileDescriptor w = p[1]) {
                b.dumpAsync(w.getFileDescriptor(), new String[] {"get_signal", nombre});
            }
            todo = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        for (String l : todo.split("\n")) {
            l = l.trim();
            if (!l.startsWith(nombre + ":")) continue;
            String v = l.substring(nombre.length() + 1).trim();
            return v.isEmpty() ? "?" : v;
        }
        return "?";
    }

    static String velocidad() throws Exception {
        for (String n : VELOCIDADES) {
            String v = senal(n);
            if (!v.equals("?")) return v;
        }
        return "?";
    }
}
