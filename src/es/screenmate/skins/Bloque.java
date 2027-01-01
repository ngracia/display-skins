package es.screenmate.skins;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * La imagen de arranque de la pantalla del volante. Esta en su memoria fija, en un bloque que lleva ademas datos sin los que no
 * enciende: solo se cambia un bloque conocido por otro firmado, se relee despues y, si algo no cuadra, se repone el que habia.
 */
final class Bloque {
    static final int LARGO = 65536;
    private static final int TODO = 262144;
    private static final String LEER = "/dev/mtd/mtd4ro", GRABAR = "/dev/mtd/mtd4";

    interface Permiso { void pedir() throws Exception; }

    private Bloque() {}

    /** Huella del bloque que lleva ahora. */
    static String actual(String host, int puerto) throws Exception { return Piel.huella(Arrays.copyOf(leer(host, puerto), LARGO)); }

    private static byte[] leer(String host, int puerto) throws Exception {
        try (Pantalla p = new Pantalla(host, puerto).archivos()) {
            byte[] b = p.bajar(LEER);
            if (b.length != TODO) throw new IOException("This display keeps its startup image in another way. Nothing was changed");
            return b;
        }
    }

    /** Lo unico distinto puede ser la imagen y su ficha: lo que hace falta para encender tiene que ser identico. */
    static boolean compatible(byte[] a, byte[] b) {
        return a.length >= LARGO && b.length == LARGO && Arrays.equals(Arrays.copyOfRange(a, 0xe0, 0x188), Arrays.copyOfRange(b, 0xe0, 0x188))
                && Arrays.equals(Arrays.copyOfRange(a, 0x1a0, 0xadf8), Arrays.copyOfRange(b, 0x1a0, 0xadf8));
    }

    static String orden(String d) {
        return "P=" + d + "\ntrap \"\" 1 15\n$P/w " + GRABAR + " $P/n 0; e=$?\n"
                + "if [ $e = 0 ]; then echo bien > $P/fin; else $P/w " + GRABAR + " $P/a 0; echo \"mal $e $?\" > $P/fin; fi\n";
    }

    static void poner(String host, int puerto, Piel s, Permiso parado) throws Exception {
        if (!s.arranque) throw new IOException("This is not a startup image");
        parado.pedir();
        byte[] antes = leer(host, puerto), viejo = Arrays.copyOf(antes, LARGO), nuevo = s.archivos.get(Piel.BLOQUE).datos, escritor = s.archivos.get(Piel.ESCRITOR).datos;
        if (Arrays.equals(viejo, nuevo)) return;
        if (!s.conocidos.contains(Piel.huella(viejo)) || !compatible(viejo, nuevo)) throw new IOException("This display has a startup image we don't know. Nothing was changed");
        String d = "/tmp/smarranque";
        byte[] guion = orden(d).getBytes(StandardCharsets.UTF_8);
        try (Pantalla p = new Pantalla(host, puerto)) {
            p.sh("mkdir " + d + " 2>/dev/null; rm -f " + d + "/fin; echo .");
        }
        try (Pantalla p = new Pantalla(host, puerto).archivos()) {
            String[] n = {"w", "n", "a", "o"};
            byte[][] x = {escritor, nuevo, viejo, guion};
            for (int i = 0; i < n.length; i++) {
                p.subir(x[i], d + "/" + n[i]);
                if (!Arrays.equals(x[i], p.bajar(d + "/" + n[i]))) throw new IOException("A file did not arrive well. Nothing was changed");
            }
        }
        parado.pedir();
        try (Pantalla p = new Pantalla(host, puerto)) {
            p.sh("chmod 755 " + d + "/w; trap '' 1 15; sh " + d + "/o </dev/null >/dev/null 2>&1 & echo ya");
        }
        String r = "";
        for (int i = 0; i < 20 && !r.contains("bien") && !r.contains("mal"); i++) {
            Thread.sleep(1000);
            try (Pantalla p = new Pantalla(host, puerto)) {
                r = p.sh("r=; read r < " + d + "/fin; echo \"r=$r\"");
            } catch (IOException e) {
                r = "";
            }
        }
        byte[] queda = leer(host, puerto);
        boolean resto = Arrays.equals(Arrays.copyOfRange(queda, LARGO, TODO), Arrays.copyOfRange(antes, LARGO, TODO));
        byte[] b = Arrays.copyOf(queda, LARGO);
        if (resto && Arrays.equals(b, nuevo)) {
            try (Pantalla p = new Pantalla(host, puerto)) {
                p.sh("rm -f " + d + "/w " + d + "/n " + d + "/a " + d + "/o " + d + "/fin; rmdir " + d);
            }
            return;
        }
        if (resto && Arrays.equals(b, viejo)) throw new IOException("It could not be saved. The startup image you had is still there");
        throw new IOException("IMPORTANT: the startup image was not saved well. Do not switch the car off, and try again now");
    }
}
