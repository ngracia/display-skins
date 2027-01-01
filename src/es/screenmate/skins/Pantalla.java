package es.screenmate.skins;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;

/** adb con la pantalla del volante: atiende una conexion cada vez y tarda un poco en volver a escuchar. Una conexion por tarea. */
final class Pantalla implements AutoCloseable {
    private static final int CNXN = 0x4e584e43, OPEN = 0x4e45504f, OKAY = 0x59414b4f, WRTE = 0x45545257, CLSE = 0x45534c43, TROZO = 4096;
    static final String SIN_SCREENMATE = "The steering wheel display does not answer. Turn on Steering wheel display in Screenmate Plus and wait for the link";
    static volatile String SIN = SIN_SCREENMATE;
    private final Socket socket;
    private final DataInputStream in;
    private final OutputStream out;
    private final ByteArrayOutputStream resto = new ByteArrayOutputStream();
    private int otro, suyo;
    private byte[] datos;

    /** De donde salen las conexiones: en un movil, de la wifi, aunque no tenga Internet y el movil prefiera los datos. */
    interface Red { Socket nueva() throws IOException; }

    static volatile Red red = Socket::new;

    /** No es una pantalla de las nuestras: no sirve de nada repetir. */
    static final class Ajena extends IOException {
        Ajena(String m) { super(m); }
    }

    Pantalla(String host, int puerto) throws Exception { this(host, puerto, 12, 30000); }

    Pantalla(String host, int puerto, int veces, int espera) throws Exception {
        Socket s = null;
        DataInputStream i = null;
        for (int n = 0; i == null; n++) {
            s = red.nueva();
            try {
                s.connect(new InetSocketAddress(host, puerto), 2000);
                s.setSoTimeout(espera);
                s.setTcpNoDelay(true);
                DataInputStream d = new DataInputStream(new BufferedInputStream(s.getInputStream()));
                s.getOutputStream().write(mensaje(CNXN, 0x01000000, TROZO, "host::\0".getBytes(StandardCharsets.UTF_8)));
                byte[] h = new byte[24];
                d.readFully(h);
                ByteBuffer t = ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN);
                int c = t.getInt(), largo = t.getInt(12);
                if (largo < 0 || largo > 1 << 20) throw new IOException("The display sent something unexpected");
                d.readFully(new byte[largo]);
                if (c != CNXN) throw new Ajena("The steering wheel display asks for a key");
                i = d;
            } catch (Ajena e) {
                s.close();
                throw e;
            } catch (IOException e) { // ocupada con la conexion anterior, o aun arrancando
                s.close();
                if (n >= veces - 1) throw new IOException(SIN);
                Thread.sleep(500);
            }
        }
        socket = s;
        in = i;
        out = s.getOutputStream();
    }

    @Override public void close() throws IOException { socket.close(); }

    String sh(String orden) throws IOException {
        abrir("shell:" + orden);
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (int c; (c = leer()) != CLSE; ) {
            if (c != WRTE) continue;
            o.write(datos);
            enviar(OKAY, 1, otro, new byte[0]);
        }
        return o.toString("UTF-8").replace("\r", "").trim();
    }

    /** Despues de esto, subir y bajar cuantas veces haga falta; sh ya no. */
    Pantalla archivos() throws IOException {
        abrir("sync:");
        return this;
    }

    void subir(byte[] b, String ruta) throws IOException {
        byte[] r = (ruta + ",33188").getBytes(StandardCharsets.UTF_8);
        mandar(cabeza("SEND", r.length, r));
        for (int o = 0; o < b.length; o += TROZO - 8) {
            int n = Math.min(TROZO - 8, b.length - o);
            mandar(cabeza("DATA", n, Arrays.copyOfRange(b, o, o + n)));
        }
        mandar(cabeza("DONE", (int) (System.currentTimeMillis() / 1000), new byte[0]));
        byte[] h = tomar(8);
        if (!es(h, "OKAY")) throw new IOException("The display did not accept a file");
    }

    byte[] bajar(String ruta) throws IOException {
        byte[] r = ruta.getBytes(StandardCharsets.UTF_8);
        mandar(cabeza("RECV", r.length, r));
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        while (true) {
            byte[] h = tomar(8);
            if (es(h, "DONE")) return o.toByteArray();
            int n = ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN).getInt(4);
            if (!es(h, "DATA") || n < 0 || n > 1 << 16 || o.size() > 8 << 20) throw new IOException("The display does not have " + ruta);
            o.write(tomar(n));
        }
    }

    private static boolean es(byte[] h, String que) { return new String(h, 0, 4, StandardCharsets.US_ASCII).equals(que); }

    private static byte[] cabeza(String id, int n, byte[] cola) {
        return ByteBuffer.allocate(8 + cola.length).order(ByteOrder.LITTLE_ENDIAN).put(id.getBytes(StandardCharsets.US_ASCII)).putInt(n).put(cola).array();
    }

    private void abrir(String s) throws IOException {
        enviar(OPEN, 1, 0, (s + "\0").getBytes(StandardCharsets.UTF_8));
        if (leer() != OKAY) throw new IOException("The display rejected the command");
        otro = suyo;
    }

    private void mandar(byte[] b) throws IOException {
        for (int o = 0; o < b.length; o += TROZO) {
            enviar(WRTE, 1, otro, Arrays.copyOfRange(b, o, Math.min(b.length, o + TROZO)));
            for (int c; (c = leer()) != OKAY; ) guardar(c);
        }
    }

    private void guardar(int c) throws IOException {
        if (c != WRTE) throw new IOException("The display closed the connection");
        resto.write(datos);
        enviar(OKAY, 1, otro, new byte[0]);
    }

    private byte[] tomar(int n) throws IOException {
        while (resto.size() < n) guardar(leer());
        byte[] b = resto.toByteArray();
        resto.reset();
        resto.write(b, n, b.length - n);
        return Arrays.copyOf(b, n);
    }

    private void enviar(int c, int a, int b, byte[] x) throws IOException {
        out.write(mensaje(c, a, b, x));
        out.flush();
    }

    private static byte[] mensaje(int c, int a, int b, byte[] x) {
        int s = 0;
        for (byte y : x) s += y & 255;
        return ByteBuffer.allocate(24 + x.length).order(ByteOrder.LITTLE_ENDIAN).putInt(c).putInt(a).putInt(b).putInt(x.length).putInt(s).putInt(~c).put(x).array();
    }

    private int leer() throws IOException {
        byte[] h = new byte[24];
        in.readFully(h);
        ByteBuffer t = ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN);
        int c = t.getInt(), n = t.getInt(12);
        suyo = t.getInt(4);
        if (n < 0 || n > 1 << 20) throw new IOException("The display sent something unexpected");
        datos = new byte[n];
        in.readFully(datos);
        return c;
    }

    static boolean quieto(String marcha, String velocidad) {
        try {
            return "1".equals(marcha) && Math.abs(Double.parseDouble(velocidad)) < 0.5;
        } catch (NumberFormatException e) {
            return "1".equals(marcha) && "?".equals(velocidad); // dormido en P no da velocidad
        }
    }

    /** Comprueba que la pantalla lleva lo que la skin espera, sube lo nuevo y lo relee. Todavia no cambia nada. Sin vez, solo deja los archivos a mano. */
    static void preparar(String host, int puerto, Piel s, String carpeta, String vez) throws Exception {
        boolean puesta;
        String hay;
        try (Pantalla p = new Pantalla(host, puerto)) {
            hay = "\n" + p.sh("mkdir " + carpeta + " 2>/dev/null; ls " + carpeta + "; echo .") + "\n";
            puesta = hay.contains("\nbase." + s.base + "\n");
        }
        StringBuilder mueve = new StringBuilder();
        try (Pantalla p = new Pantalla(host, puerto).archivos()) {
            if (!puesta) {
                // Con otra skin puesta no se ven los originales, pero ya se miraron: la memoria fija no cambia sin reiniciar.
                for (Map.Entry<String, Piel.Pieza> o : s.originales.entrySet()) {
                    if (!Piel.igual(o.getValue(), p.bajar(Piel.destino(o.getKey())))) {
                        throw new IOException("This skin is for version " + s.base + " of the display. Nothing was changed");
                    }
                }
                p.subir(new byte[] {'1'}, carpeta + "/base." + s.base);
            }
            for (Map.Entry<String, Piel.Pieza> e : s.archivos.entrySet()) {
                Piel.Pieza x = e.getValue();
                String q = Piel.nombre(e.getKey(), x), marca = "v." + q.substring(2);
                if (hay.contains("\n" + marca + "\n") && hay.contains("\n" + q + "\n")) continue; // ya se subio y se comprobo
                // Con otro nombre: escribir sobre un archivo que la pantalla esta usando la dejaria congelada.
                p.subir(x.datos, carpeta + "/t." + q);
                if (!Piel.igual(x, p.bajar(carpeta + "/t." + q))) throw new IOException("A file did not arrive well. Nothing was changed");
                mueve.append("mv ").append(carpeta).append("/t.").append(q).append(' ').append(carpeta).append('/').append(q)
                        .append(" && : > ").append(carpeta).append('/').append(marca).append(" || echo mal; ");
                hay += q + "\n" + marca + "\n"; // dos archivos iguales se suben una vez
            }
        }
        if (mueve.length() > 0) try (Pantalla p = new Pantalla(host, puerto)) {
            if (!p.sh(mueve + "echo ya").equals("ya")) throw new IOException("A file did not arrive well. Nothing was changed");
        }
        if (vez == null) return; // solo adelantar trabajo
        try (Pantalla p = new Pantalla(host, puerto).archivos()) {
            p.subir(s.orden(carpeta, vez).getBytes(StandardCharsets.UTF_8), carpeta + "/pon." + vez);
        }
    }

    static void lanzar(String host, int puerto, String carpeta, String vez) throws Exception {
        try (Pantalla p = new Pantalla(host, puerto)) {
            p.sh("trap '' 1 15; sh " + carpeta + "/pon." + vez + " </dev/null >/dev/null 2>&1 & echo ya");
        }
        for (int i = 0; i < 24; i++) {
            Thread.sleep(1000);
            try (Pantalla p = new Pantalla(host, puerto)) {
                String r = p.sh("[ -f " + carpeta + "/mal." + vez + " ] && echo mal; [ -f " + carpeta + "/fin." + vez + " ] && echo fin; echo .");
                if (r.contains("mal")) break;
                if (r.contains("fin")) return;
            }
        }
        throw new IOException("The skin did not start. The display restarts on its own with its usual look");
    }
}
