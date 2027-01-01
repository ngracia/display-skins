package es.screenmate.skins;

import java.io.IOException;

/** Desde un movil no hay señales del Screenmate: la marcha y la velocidad se leen del programa de la pantalla, que las recibe del coche. */
final class Marcha {
    static final String APARCA = "Park the car first (P). Nothing was changed";
    /** nativo/marcha.c, compilado con nativo/marcha.py. */
    private static final String PROGRAMA = "f0VMRgEBAQAAAAAAAAAAAAIAKAABAAAAVAABADQAAAAAAAAAAAIABTQAIAABACgAAAAAAAEAAAAAAAAAAAABAAAAAQAcAwAAHAMAAAUAAAAAEAAADQCg4YzQTeII4JDlDGCQ5QAAkOUDAFDjBwAACgIAoOMBcKDjABCg4wAgoOMAMKDjAECg4wBQoOMAAADvAADW5fDBAeMdwEDjAABQ4woAAAoBIIbiABCg4zAwQOIgQIDjOQBQ4wEA0uRXMESCARKD4QAAUOP3//8aDMCB4A4AoOEAYKDjBXCg4wAQoOMAIKDjADCg4wBAoOMAUKDjAAAA7wDgoOFksKDjIICg4w2goOEAkKDjDgCg4bRwoOMMEI3icCCg4wAwoOMMQKDhAFCg4wAAAO9wAFDjBQAACgEAoOMBcKDjABCg4wAgoOMAQKDjAAAA7xAQ3eWIsI3liACd5QAAUOMKAKDhGAAACg0AoOGEYI3liCCd5QIAUeEFAAA6iCCd5YQwneUCEEHgATCD4oQwjeX2///qhCCd5TAgguIBIMDkiDCd5QogoONkAFPjiCCdFQogQhISL28RoiKgEYggjeWIIJ3lAABS4+f//xoAIKDhAYDC5CgQ3eWIsI3liDCd5QAAU+MXAAAKAgCg4YRgjeWIIJ3lAgBR4QUAADqIIJ3lhDCd5QIQQeABMIPihDCN5fb//+qEIJ3lMCCC4gAgwOWIMJ3lCiCg42QAU+OIIJ0VCiBCEhIvbxGiIqARiCCN5QEggOLk///qAYDA5QIAgOJNEN3liLCN5YggneUAAFLjFQAACoRgjeWIIJ3lAgBR4QUAADqIIJ3lhDCd5QIQQeABMIPihDCN5fb//+qEIJ3lMCCC4gEgwOSIMJ3lCiCg42QAU+OIIJ0VCiBCEhIvbxGiIqARiCCN5eb//+oKEKDjBHCg4wAQwOUBAKDjChCg4QwgoOMAMKDjAECg4wBQoOMAAADvAZCJ4gACDON8YI3l6wtA4wAQoOOAAI3lACCg4wYAWeN8AI3ionCg4wAAAO9+//8aAXCg4wAAoOMAAADv/P//6g==";

    private Marcha() {}

    /** Falla si no esta en P y parado, o si no se puede saber. */
    static void aparcado(String host, int puerto, String carpeta) throws Exception {
        byte[] b = java.util.Base64.getDecoder().decode(PROGRAMA);
        String q = carpeta + "/m." + Piel.huella(b).substring(0, 16);
        boolean hay;
        try (Pantalla p = new Pantalla(host, puerto)) {
            hay = p.sh("mkdir " + carpeta + " 2>/dev/null; [ -f " + q + " ] && echo lector; echo .").contains("lector");
        }
        if (!hay) {
            try (Pantalla p = new Pantalla(host, puerto).archivos()) {
                p.subir(b, carpeta + "/t.marcha");
                if (!java.util.Arrays.equals(b, p.bajar(carpeta + "/t.marcha"))) throw new IOException("A file did not arrive well. Nothing was changed");
            }
            try (Pantalla p = new Pantalla(host, puerto)) {
                if (!p.sh("chmod 755 " + carpeta + "/t.marcha && mv " + carpeta + "/t.marcha " + q + " && echo ya").equals("ya")) throw new IOException("A file did not arrive well. Nothing was changed");
            }
        }
        String r;
        try (Pantalla p = new Pantalla(host, puerto)) {
            r = p.sh(orden(q));
        }
        Boolean e = parado(r);
        if (e == null) throw new IOException("The display does not say if the car is parked. Wait until it shows the car's data and try again. Nothing was changed");
        if (!e) throw new IOException(APARCA);
    }

    static String actualiza(byte[] programa) {
        int o = 0xb7854;
        if (programa.length < o + 16) return "?";
        StringBuilder h = new StringBuilder();
        for (int i = 0; i < 16; i++) h.append(String.format("%02x", programa[o + i]));
        boolean servidor = new String(programa, java.nio.charset.StandardCharsets.ISO_8859_1).contains(".iothub.aliyuncs.com");
        return h.toString().equals("0010a0e3001080e5041080e50200e0e3") && !servidor ? "no" : h.toString().startsWith("f0432de9") && servidor ? "si" : "?";
    }

    static String orden(String q) {
        return "for p in /proc/[0-9]*; do while read a b c d e f; do case \"$b$f\" in r-xp*/libzkgui.so) " + q + " $p/mem ${a%%-*}; break 2;; esac; done < $p/maps; done 2>/dev/null; echo .";
    }

    /** Seis lecturas seguidas de velocidad, marcha (0 y 1 son P) y bateria. null si no se sabe: sin bateria aun no han llegado datos del coche. */
    static Boolean parado(String r) {
        int n = 0;
        boolean quieto = true;
        for (String l : r.split("\n")) {
            String[] x = l.trim().split(" ");
            if (x.length != 3 || !l.trim().matches("[0-9]{3} [0-9]{3} [0-9]{3}")) continue;
            int bateria = Integer.parseInt(x[2]);
            if (bateria < 1 || bateria > 100) return null;
            quieto &= x[0].equals("000") && (Integer.parseInt(x[1]) & 7) < 2;
            n++;
        }
        return n == 6 ? (Boolean) quieto : null;
    }
}
