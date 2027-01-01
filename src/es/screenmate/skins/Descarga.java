package es.screenmate.skins;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.Set;

/** Deja en la carpeta las skins que trae la app y las que haya nuevas en GitHub. No manda nada, y solo guarda lo que lleva nuestra firma. */
final class Descarga {
    private static final String REPO = "ngracia/tesla-steering-wheel-display-skins";

    private Descarga() {}

    /** Las de dentro de la app. Una mas nueva que ya se hubiera bajado no se pisa. */
    static void incluidas(File carpeta) throws Exception {
        for (String n : new String(recurso("index.txt"), StandardCharsets.UTF_8).split("\n")) {
            byte[] b = recurso(n);
            File f = new File(carpeta, n);
            if (!f.exists() || version(Files.readAllBytes(f.toPath())) < version(b)) Pieles.guardar(f, b);
        }
    }

    private static int version(byte[] b) {
        try {
            return Integer.parseInt(Piel.leer(b, Piel.clave(Piel.CLAVE)).version);
        } catch (Exception e) {
            return -1;
        }
    }

    private static byte[] recurso(String n) throws IOException {
        try (InputStream i = Descarga.class.getClassLoader().getResourceAsStream("assets/skins/" + n)) {
            if (i == null) throw new IOException("The app is damaged: " + n);
            return leer(i);
        }
    }

    static void nuevas(File carpeta) throws Exception {
        org.json.JSONArray l = new org.json.JSONArray(new String(pedir("https://api.github.com/repos/" + REPO + "/contents/skins"), StandardCharsets.UTF_8));
        Set<String> hay = new HashSet<>();
        for (int i = 0; i < l.length() && i < 100; i++) {
            org.json.JSONObject o = l.getJSONObject(i);
            String n = o.getString("name");
            if (!n.endsWith(".zip") || !Piel.valida(n.substring(0, n.length() - 4)) || !hay.add(n)) continue;
            File f = new File(carpeta, n);
            byte[] tengo = f.exists() ? Files.readAllBytes(f.toPath()) : null;
            if (tengo != null && git(tengo).equals(o.getString("sha"))) continue;
            byte[] b = pedir("https://raw.githubusercontent.com/" + REPO + "/main/skins/" + n);
            // Una sin firma o estropeada no llega a guardarse; una mas vieja que la que ya hay, tampoco.
            if (version(b) < 0) throw new IOException(n + " is damaged or not signed by us");
            if (tengo == null || version(b) >= version(tengo)) Pieles.guardar(f, b);
        }
    }

    /** La huella con la que GitHub nombra los archivos. */
    static String git(byte[] b) throws Exception {
        MessageDigest d = MessageDigest.getInstance("SHA-1");
        d.update(("blob " + b.length + "\0").getBytes(StandardCharsets.UTF_8));
        StringBuilder s = new StringBuilder();
        for (byte x : d.digest(b)) s.append(String.format("%02x", x));
        return s.toString();
    }

    /** readAllBytes no existe antes de Android 13. */
    private static byte[] leer(InputStream i) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] b = new byte[16384];
        for (int n; (n = i.read(b)) > 0; ) {
            if (o.size() > 8 << 20) throw new IOException("The file is too large");
            o.write(b, 0, n);
        }
        return o.toByteArray();
    }

    private static byte[] pedir(String u) throws IOException {
        HttpURLConnection h = (HttpURLConnection) new URL(u).openConnection();
        try {
            h.setConnectTimeout(8000);
            h.setReadTimeout(20000);
            h.setRequestProperty("User-Agent", "display-skins");
            int c = h.getResponseCode();
            if (c != 200) throw new IOException("GitHub answered with error " + c);
            try (InputStream i = h.getInputStream()) {
                return leer(i);
            }
        } finally {
            h.disconnect();
        }
    }
}
