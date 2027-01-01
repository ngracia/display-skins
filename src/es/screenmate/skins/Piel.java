package es.screenmate.skins;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Una skin para la pantalla del volante: un zip con skin.txt, su firma, dos fotos y los archivos. Sin Android, para poder probarlo. */
final class Piel {
    static final String CLAVE = "MIIBojANBgkqhkiG9w0BAQEFAAOCAY8AMIIBigKCAYEAxTdyyu2wo7Suumx64xAZPbeYL7hKxtjv8Op9Gw4RBnZd0OFY+gDcR8guvipqlJ4ryByxAbk14LuLq1gu0fA2isOZBFsKQ0zt+rH/nYWRPFFBykxT8DOnfhgtQ4WbR/tPtPAxiW8DGQ7Ury9kkvtLpvKnz9kc0WUh0I3q0aYaVey33109/X5enzHvG4TO6EbZAIPM9gsQh9usiLkQgmda71NOznXdl8EtpsU/MFirFrl18ZlwK+e6TvIOA6gaRI+ZzqdINuwnHEXCBrX0pLljEuecPZGlaDjd5lFEqphY3HlRTpT0o2ULKTq3K22igQ4472zb6NbvHRr7mxH70VlVq8uVbnQgp2U5FhzXQ8TtpLiusnc606BWekKZzUrGNuBN+t7z3InU551QKkW7pxWXIQLF0FSnp5q0jxc2srUVkv6GfZSdfePnsG4HI/aFk0w6NI9DkJSeloXhI6g9D1At/8Bi60Z2x2jz9+/4dGxMLZfXxQGRX/Izhm4XPK9BQMEHAgMBAAE=";
    private static final int TOPE = 4 << 20;
    private static final String RUTA = "[A-Za-z0-9_]+(/[A-Za-z0-9_]+)*\\.(png|ftu)";
    /** Lo unico que puede ir fuera de /res/ui, y solo en el formato 2: el programa de la pantalla y el receptor de imagenes. */
    static final String PROGRAMA = "program", RECEPTOR = "receiver";

    static final class Pieza {
        int largo;
        String huella;
        byte[] datos;
    }

    String id, version, base, titulo, texto;
    /** Lo que esta skin enseña con datos del Screenmate (ver Datos), y que se ve en el sitio del mapa si no lo hay. */
    String necesita = "power temps charge cruise cams", solo = "";
    private boolean dos;
    /** Formato 3: no es una skin sino la imagen de arranque, que va en la memoria fija. Trae el bloque entero y el programa que lo graba. */
    boolean arranque;
    static final String BLOQUE = "boot", ESCRITOR = "writer";
    /** Huellas de los bloques de arranque que conocemos: si la pantalla lleva otra cosa, no se toca. */
    final java.util.Set<String> conocidos = new java.util.HashSet<>();
    /** Lo que tiene que llevar la pantalla de fabrica y lo que se pone encima, por ruta dentro de /res/ui (o PROGRAMA y RECEPTOR). */
    final Map<String, Pieza> originales = new LinkedHashMap<>(), archivos = new LinkedHashMap<>(), fotos = new LinkedHashMap<>();

    private Piel() {}

    static PublicKey clave(String b64) throws Exception {
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(b64)));
    }

    /** Falla si la firma no es la nuestra, si falta o sobra algo o si algun archivo no es el firmado. */
    static Piel leer(byte[] zip, PublicKey clave) throws Exception {
        Map<String, byte[]> todo = new LinkedHashMap<>();
        int suma = 0;
        try (ZipInputStream z = new ZipInputStream(new ByteArrayInputStream(zip))) {
            byte[] b = new byte[8192];
            for (ZipEntry e; (e = z.getNextEntry()) != null; ) {
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                for (int n; (n = z.read(b)) > 0; ) {
                    if ((suma += n) > TOPE) throw new IOException("The skin is too large");
                    o.write(b, 0, n);
                }
                if (todo.size() > 40 || todo.put(e.getName(), o.toByteArray()) != null) throw new IOException("The skin is damaged");
            }
        }
        byte[] t = todo.remove("skin.txt"), firma = todo.remove("firma");
        if (t == null || firma == null) throw new IOException("This is not a skin");
        Signature s = Signature.getInstance("SHA256withRSA");
        s.initVerify(clave);
        s.update(t);
        boolean bien;
        try {
            bien = s.verify(firma);
        } catch (java.security.SignatureException e) {
            bien = false;
        }
        if (!bien) throw new IOException("The skin is not signed by us");
        Piel p = new Piel();
        String[] l = new String(t, StandardCharsets.UTF_8).split("\n");
        p.dos = l[0].equals("screenmate-plus-skin 2");
        p.arranque = l[0].equals("screenmate-plus-skin 3");
        if (!p.dos && !p.arranque && !l[0].equals("screenmate-plus-skin 1")) throw new IOException("This skin needs a newer version of the app");
        for (int i = 1; i < l.length; i++) {
            int c = l[i].indexOf(' ');
            String q = l[i].substring(0, c), v = l[i].substring(c + 1);
            switch (q) {
                case "id": p.id = v; break;
                case "version": p.version = v; break;
                case "base": p.base = v; break;
                case "title": p.titulo = v; break;
                case "about": p.texto = v; break;
                case "needs":
                    if (!v.matches("[a-z ]{1,100}")) throw new IOException("The skin is damaged");
                    p.necesita = v;
                    break;
                case "alone": p.solo = v; break;
                case "known":
                    if (!p.arranque || !v.matches("[0-9a-f]{64}")) throw new IOException("The skin is damaged");
                    p.conocidos.add(v);
                    break;
                case "original": p.pieza(p.originales, v, null, ""); break;
                case "file": p.pieza(p.archivos, v, todo, "f/"); break;
                case "photo": p.pieza(p.fotos, v, todo, ""); break;
                default: throw new IOException("This skin needs a newer version of the app");
            }
        }
        if (!todo.isEmpty() || p.archivos.isEmpty() || !(p.arranque ? p.bloque() : p.originales.keySet().containsAll(p.archivos.keySet())) || !valida(p.id)
                || p.version == null || p.base == null || p.titulo == null || p.texto == null) throw new IOException("The skin is damaged");
        return p;
    }

    private boolean bloque() {
        return originales.isEmpty() && archivos.size() == 2 && archivos.containsKey(ESCRITOR) && archivos.containsKey(BLOQUE)
                && archivos.get(BLOQUE).largo == Bloque.LARGO && conocidos.contains(archivos.get(BLOQUE).huella);
    }

    private static boolean especial(String r) { return r.equals(PROGRAMA) || r.equals(RECEPTOR); }

    /** Donde va cada cosa en la pantalla. */
    static String destino(String r) {
        return r.equals(PROGRAMA) ? "/res/lib/libzkgui.so" : r.equals(RECEPTOR) ? "/data/sm/obst" : "/res/ui/" + r;
    }

    static boolean valida(String id) { return id != null && id.matches("[a-z0-9]{1,20}"); }

    private void pieza(Map<String, Pieza> donde, String v, Map<String, byte[]> todo, String delante) throws Exception {
        String[] x = v.split(" ");
        if (x.length != 3 || !(x[2].matches(donde == fotos ? "(day|night)\\.jpg" : arranque ? BLOQUE + "|" + ESCRITOR : RUTA) || dos && donde != fotos && especial(x[2]))) throw new IOException("The skin is damaged");
        Pieza p = new Pieza();
        p.largo = Integer.parseInt(x[0]);
        p.huella = x[1];
        if (todo != null && !igual(p, p.datos = todo.remove(delante + x[2]))) throw new IOException("The skin is damaged");
        if (donde.put(x[2], p) != null) throw new IOException("The skin is damaged");
    }

    static boolean igual(Pieza p, byte[] b) throws Exception { return b != null && b.length == p.largo && huella(b).equals(p.huella); }

    static String huella(byte[] b) throws Exception {
        StringBuilder h = new StringBuilder();
        for (byte y : MessageDigest.getInstance("SHA-256").digest(b)) h.append(String.format("%02x", y));
        return h.toString();
    }

    /** Nombre en la memoria de la pantalla: por contenido, para no subir dos veces lo mismo. Lo grande va con p, que se guarda entre skins. */
    static String nombre(String r, Pieza p) { return (especial(r) ? "p." : "c.") + p.huella.substring(0, 16); }

    /**
     * Lo que ejecuta la pantalla: pone la skin encima de la de siempre, sin escribir en su memoria fija. Si en 90 s no ha
     * terminado bien (ok.N), o si algo falla, se reinicia y vuelve la de siempre. No hay sleep ni grep: se espera con ping.
     */
    String orden(String carpeta, String vez) {
        StringBuilder s = new StringBuilder("P=" + carpeta + "\nV=" + vez + "\ntrap \"\" 1 15\n"
                + "vivo() { for p in /proc/[0-9]*; do n=; read n < $p/comm; case \"$n\" in zkgui*) return 0;; esac; done 2>/dev/null; return 1; }\n"
                // viva de verdad: con su biblioteca cargada. Si no, el proceso existe pero la imagen esta congelada.
                + "carga() { for p in /proc/[0-9]*; do n=; read n < $p/comm; case \"$n\" in zkgui*) while read a; do case \"$a\" in *libzkgui.so*) return 0;; esac; done < $p/maps;; esac; done 2>/dev/null; return 1; }\n"
                + "(trap \"\" 1 15; ping -c 90 127.0.0.1; [ -f $P/ok.$V ] || reboot) </dev/null >/dev/null 2>&1 &\n"
                + "A=0; vivo && A=1\nsetprop ctl.stop zkswe\nfor i in 1 2 3; do vivo || break; ping -c 2 127.0.0.1 >/dev/null; done\n");
        // El receptor de imagenes se cierra para poder cambiarlo; la pantalla lo vuelve a abrir sola.
        String cierra = "for p in /proc/[0-9]*; do n=; read n < $p/comm; [ \"$n\" = obst ] && kill -9 ${p##*/}; done 2>/dev/null\n";
        s.append(cierra);
        // Quita todo lo de la skin anterior, sea cual sea. Varias vueltas: la lista cambia al ir quitando.
        s.append("for i in 1 2 3 4 5 6; do while read a b c; do case \"$b\" in /res/ui/*|/res/lib/libzkgui.so|/data/sm/obst|/data/preferences.json) umount $b;; esac; done < /proc/mounts; done 2>/dev/null\n");
        StringBuilder usa = new StringBuilder();
        for (Map.Entry<String, Pieza> x : archivos.entrySet()) {
            String r = x.getKey(), q = nombre(r, x.getValue());
            if (r.equals(RECEPTOR)) s.append("chmod 755 $P/").append(q).append('\n');
            s.append("mount -o bind $P/").append(q).append(' ').append(destino(r)).append(" || { echo mount > $P/mal.$V; reboot; exit 1; }\n");
            usa.append(usa.length() == 0 ? "" : "|").append(q.substring(2));
        }
        if (archivos.containsKey(RECEPTOR)) s.append(cierra);
        return s + "setprop ctl.start zkswe\nping -c 7 127.0.0.1 >/dev/null\n"
                + "if [ $A = 1 ] && ! carga; then echo closed > $P/mal.$V; reboot; exit 1; fi\necho " + id + " > $P/puesta\n"
                // los archivos de la anterior ya no los usa nadie: la memoria de la pantalla es poca
                + "for f in $P/[0-9]*.* $P/c.* $P/t.*" + (archivos.containsKey(PROGRAMA) ? " $P/p.*" : "") + "; do [ -f $f ] || continue; h=${f##*.}; case \"$h\" in " + usa + ") ;; *) rm -f $f; rm -f $P/v.$h;; esac; done 2>/dev/null\n: > $P/ok.$V\n: > $P/fin.$V\n";
    }
}
