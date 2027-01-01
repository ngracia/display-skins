package es.screenmate.skins;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Skins de la pantalla del volante. Root lo lanza como root con app_process: lista, adelantar, probar, puesta y quitar. La skin va
 * montada encima de la de siempre y desaparece al reiniciar la pantalla; aqui no se escribe nunca en su memoria fija.
 */
public final class Pieles {
    static final String CARPETA = "/tmp/smskin";
    static File COPIA = new File("/data/local/tmp/display-skins");
    /** La pantalla, en la red propia que monta Screenmate Plus. Movil pone aqui la que encuentra en la wifi. */
    static volatile String PANTALLA = "10.77.0.2";

    interface Parado { void mirar() throws Exception; }

    /** Como se sabe que el coche esta aparcado: lo dice el Screenmate o, desde un movil, la propia pantalla. */
    static volatile Parado parado = () -> {
        if (!Pantalla.quieto(Coche.senal(Coche.MARCHA), Coche.velocidad())) throw new IOException(Marcha.APARCA);
    };

    private Pieles() {}

    public static void main(String[] a) {
        String r;
        COPIA.mkdirs();
        // De una en una: dos a la vez se pisarian los archivos en la pantalla. Si el proceso muere, Android suelta el cerrojo.
        try (java.io.RandomAccessFile f = new java.io.RandomAccessFile(new File(COPIA, "lock"), "rw"); java.nio.channels.FileLock l = f.getChannel().lock()) {
            r = "ok " + hacer(a, System.out);
        } catch (Exception e) {
            r = "error " + (e.getMessage() == null ? e.toString() : e.getMessage());
        }
        System.out.println("result=" + r.replace('\n', ' '));
        System.out.flush();
        Runtime.getRuntime().halt(0);
    }

    static String hacer(String[] a, java.io.PrintStream sale) throws Exception {
        switch (a[0]) {
            case "lista": return lista(sale);
            case "probar": return probar(a[1]);
            case "adelantar":
                aparcado();
                Pantalla.preparar(PANTALLA, 5555, suya(a[1]), CARPETA, null);
                return "";
            case "quitar":
                aparcado();
                try (Pantalla p = pantalla()) {
                    p.sh("trap '' 1 15; (trap '' 1 15; ping -c 2 127.0.0.1; reboot) </dev/null >/dev/null 2>&1 &");
                }
                return "";
            case "puesta": return puesta();
            case "arranque":
                Bloque.poner(PANTALLA, 5555, skin(a[1]), Pieles::aparcado);
                return "";
            case "arrancada": return arrancada();
            case "actualiza": return actualiza(PANTALLA, 5555);
            case "enlace": return enlace() ? "si" : "no";
            default: throw new IllegalArgumentException(a[0]);
        }
    }

    private static Pantalla pantalla() throws Exception { return new Pantalla(PANTALLA, 5555); }

    /** Sin la marcha confirmada en P y parado no se toca la pantalla. */
    private static void aparcado() throws Exception { parado.mirar(); }

    private static PublicKey clave() throws Exception { return Piel.clave(Piel.CLAVE); }

    /** Las baja si hay Internet; si no, enseña las que ya estaban. Una linea por skin, y al final el motivo si no se pudo mirar. */
    private static String lista(java.io.PrintStream sale) throws Exception {
        COPIA.mkdirs();
        Descarga.incluidas(COPIA);
        String aviso = "";
        try {
            Descarga.nuevas(COPIA);
        } catch (Exception e) {
            aviso = e instanceof java.net.UnknownHostException ? "no Internet" : e instanceof IOException && e.getMessage() != null ? e.getMessage() : e.toString();
        }
        File[] f = COPIA.listFiles((d, n) -> n.endsWith(".zip"));
        List<String> l = new ArrayList<>();
        if (f != null) {
            java.util.Arrays.sort(f);
            for (File x : f) {
                try {
                    Piel p = Piel.leer(Files.readAllBytes(x.toPath()), clave());
                    if (!x.getName().equals(p.id + ".zip")) continue;
                    for (Map.Entry<String, Piel.Pieza> q : p.fotos.entrySet()) guardar(new File(COPIA, p.id + "-" + q.getKey()), q.getValue().datos);
                    l.add((p.arranque ? "boot=" : "skin=") + p.id + "\t" + p.version + "\t" + p.titulo + "\t" + p.texto + "\t" + p.necesita + "\t" + p.solo + " ");
                } catch (Exception e) {
                    System.err.println("skin " + x.getName() + ": " + e.getMessage());
                }
            }
        }
        for (String s : l) sale.println(s);
        return aviso;
    }

    static void guardar(File f, byte[] b) throws IOException {
        File t = new File(f.getPath() + ".tmp");
        Files.write(t.toPath(), b);
        Files.move(t.toPath(), f.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

    private static Piel skin(String id) throws Exception {
        if (!Piel.valida(id)) throw new IOException("Unknown skin");
        Piel s = Piel.leer(Files.readAllBytes(new File(COPIA, id + ".zip").toPath()), clave());
        if (!s.id.equals(id)) throw new IOException("The skin is damaged");
        return s;
    }

    private static Piel suya(String id) throws Exception {
        Piel s = skin(id);
        if (s.arranque) throw new IOException("This is not a skin");
        return s;
    }

    /** La imagen de arranque que lleva la pantalla, o vacio si no es una de las nuestras. */
    private static String arrancada() throws Exception {
        String h = Bloque.actual(PANTALLA, 5555);
        File[] f = COPIA.listFiles((d, n) -> n.endsWith(".zip"));
        if (f != null) for (File x : f) {
            Piel p = Piel.leer(Files.readAllBytes(x.toPath()), clave());
            if (p.arranque && p.archivos.get(Piel.BLOQUE).huella.equals(h)) return p.id;
        }
        return "";
    }

    /** La pone y, si arranca bien, la deja hasta que se apague la pantalla. Si no arranca, la pantalla se reinicia sola con la de siempre. */
    private static String probar(String id) throws Exception {
        Piel s = suya(id);
        aparcado();
        String vez = String.valueOf(System.currentTimeMillis() / 1000);
        Pantalla.preparar(PANTALLA, 5555, s, CARPETA, vez);
        aparcado();
        Pantalla.lanzar(PANTALLA, 5555, CARPETA, vez);
        return vez;
    }

    /** Si la pantalla puede actualizarse sola por Internet: "no" si la funcion que lo arranca esta anulada en su programa, "si" si es la de fabrica. Solo mira. */
    static String actualiza(String host, int puerto) throws Exception {
        byte[] b;
        try (Pantalla p = new Pantalla(host, puerto).archivos()) {
            b = p.bajar(Piel.destino(Piel.PROGRAMA));
        }
        return Marcha.actualiza(b);
    }

    /** Si la pantalla tiene ahora el enlace con el Screenmate: lo apunta su propio guion. */
    private static boolean enlace() throws Exception {
        try (Pantalla p = pantalla()) {
            return p.sh("if [ -e /tmp/sm/b5 ] || [ -e /tmp/sm/b2 ]; then echo enlace; else echo solo; fi").contains("enlace");
        }
    }

    /** La skin que lleva ahora la pantalla, o vacio si es la de siempre. */
    private static String puesta() throws Exception {
        try (Pantalla p = pantalla()) {
            String id = p.sh("v=; read v < " + CARPETA + "/puesta; echo \"v=$v\"").trim();
            id = id.substring(id.lastIndexOf("v=") + 2);
            return Piel.valida(id) ? id : "";
        }
    }
}
