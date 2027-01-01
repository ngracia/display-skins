package es.screenmate.skins;

import java.util.ArrayList;
import java.util.List;

/** Que enseña una skin con la pantalla sola y que necesita al Screenmate con Screenmate Plus. Sale de las lineas needs y alone del paquete. */
final class Datos {
    private Datos() {}

    static String siempre() {
        return "Speed, gear and speed limit; battery and range; lights, indicators, doors and warnings; outside temperature, time and odometer.";
    }

    /** Lo que funciona de otra manera sin Screenmate. */
    static String distinto(String necesita) {
        return tiene(necesita, "power") ? "Motor power: taken from the display's own data, slower and approximate. Used and recovered energy, where the skin shows them, too." : "";
    }

    static List<String> falta(String necesita, String solo) {
        List<String> l = new ArrayList<>();
        if (tiene(necesita, "map")) l.add("Map and arrival time (still in development)." + (solo.trim().isEmpty() ? "" : " " + solo.trim()));
        if (tiene(necesita, "cams")) l.add("Turn signal cameras on the display, and its front camera on Screenmate's screen");
        if (tiene(necesita, "cruise")) l.add("Cruise set speed");
        if (tiene(necesita, "charge")) l.add("Charging power and time left");
        if (tiene(necesita, "temps")) l.add("Battery and cabin temperature");
        return l;
    }

    static boolean tiene(String necesita, String que) { return (" " + necesita + " ").contains(" " + que + " "); }
}
