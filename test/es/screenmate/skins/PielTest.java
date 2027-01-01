package es.screenmate.skins;

import java.io.*;
import java.net.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;

/** Skins: firma, paquetes manipulados y carga en una pantalla simulada que habla adb. Con una carpeta, comprueba ademas los paquetes de verdad. */
final class PielTest {
    static final Map<String, byte[]> disco = Collections.synchronizedMap(new TreeMap<>());
    static volatile boolean estropea, falla;
    static volatile int visitas;
    static volatile String ejecutado = "";

    /** Con "pantalla", hace de pantalla en el puerto 5555 para probar la app en un emulador. */
    static void pantalla(String paquete) throws Exception {
        disco.put("/tmp/smskin/base.v29", new byte[1]);
        byte[] m = new byte[262144];
        System.arraycopy(Piel.leer(Files.readAllBytes(Paths.get(paquete)), Piel.clave(Piel.CLAVE)).archivos.get("boot").datos, 0, m, 0, 65536);
        disco.put("/dev/mtd/mtd4ro", m);
        disco.put("/res/lib/libzkgui.so", Piel.leer(Files.readAllBytes(Paths.get(paquete).resolveSibling("plaid15.zip")), Piel.clave(Piel.CLAVE)).archivos.get("program").datos);
        new Thread(() -> { // ordenes por teclado: marcha 000 004 057, enlace, solo
            try (BufferedReader t = new BufferedReader(new InputStreamReader(System.in))) { for (String l; (l = t.readLine()) != null; ) if (l.matches("[0-9 ]{11}")) marcha = l; else enlace = l; } catch (IOException e) { /* fin */ }
        }).start();
        try (ServerSocket s = new ServerSocket(5555, 5, InetAddress.getLoopbackAddress())) {
            while (true) try (Socket c = s.accept()) { atiende(c); } catch (IOException e) { /* la app ha colgado */ }
        }
    }

    static volatile String marcha = "000 001 057", puesta = "", enlace = "solo";

    public static void main(String[] a) throws Exception {
        if (a.length == 2 && a[0].equals("pantalla")) { pantalla(a[1]); return; }
        marchas();
        KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
        g.initialize(2048);
        KeyPair k = g.generateKeyPair(), otra = g.generateKeyPair();
        byte[] era = new byte[9000], nueva = new byte[20000];
        new Random(1).nextBytes(era);
        new Random(2).nextBytes(nueva);
        String m = "screenmate-plus-skin 1\nid prueba\nversion 1\nbase v29\ntitle Una\nabout Dos\noriginal " + era.length + " " + sha(era) + " a/b.png\nfile " + nueva.length + " " + sha(nueva) + " a/b.png\n";
        Piel p = Piel.leer(zip(m, k, "f/a/b.png", nueva), k.getPublic());
        exigir(p.id.equals("prueba") && p.archivos.get("a/b.png").datos.length == 20000, "lectura");
        rechaza(zip(m, otra, "f/a/b.png", nueva), k, "otra firma");
        rechaza(zip(m, k, "f/a/b.png", era), k, "archivo cambiado");
        rechaza(zip(m, k), k, "falta el archivo");
        rechaza(zip(m, k, "f/a/b.png", nueva, "f/x.png", era), k, "sobra un archivo");
        rechaza(zip(m.replace("a/b.png", "../b.png"), k, "f/../b.png", nueva), k, "ruta hacia fuera");
        rechaza(zip(m.replace("a/b.png", "a/b.so"), k, "f/a/b.so", nueva), k, "un programa");
        rechaza(zip(m.replace("id prueba", "id x;reboot"), k, "f/a/b.png", nueva), k, "nombre con ordenes");
        rechaza(zip(m.replace("skin 1", "skin 3"), k, "f/a/b.png", nueva), k, "formato nuevo");
        rechaza(zip(m.replace("a/b.png", "program"), k, "f/program", nueva), k, "programa en el formato 1");
        String m2 = m.replace("skin 1", "skin 2");
        rechaza(zip(m2.replace("a/b.png", "lib/otro.so"), k, "f/lib/otro.so", nueva), k, "otro programa");
        Piel dos = Piel.leer(zip(m2.replace("a/b.png", "program") + "original 9000 " + sha(era) + " receiver\nfile 20000 " + sha(nueva) + " receiver\n", k, "f/program", nueva, "f/receiver", nueva), k.getPublic());
        exigir(dos.orden("/x", "3").contains("mount -o bind $P/p." + sha(nueva).substring(0, 16) + " /res/lib/libzkgui.so ||") && dos.orden("/x", "3").contains("chmod 755 $P/p." + sha(nueva).substring(0, 16) + "\nmount -o bind $P/p." + sha(nueva).substring(0, 16) + " /data/sm/obst ||"), "rutas del programa");
        guion(dos);
        arranque(k);
        rechaza(new byte[100], k, "no es un zip");

        exigir(Pantalla.quieto("1", "0") && Pantalla.quieto("1", "0.0") && Pantalla.quieto("1", "?"), "en P");
        exigir(!Pantalla.quieto("4", "0") && !Pantalla.quieto("1", "3") && !Pantalla.quieto("?", "0") && !Pantalla.quieto("2", "?"), "fuera de P");

        try (ServerSocket s = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Thread t = new Thread(() -> { while (true) try (Socket c = s.accept()) { if (++visitas % 3 == 1) { c.setSoLinger(true, 0); continue; } atiende(c); } catch (EOFException | SocketException e) { if (s.isClosed()) return; } catch (Exception e) { e.printStackTrace(); } });
            t.setDaemon(true);
            t.start();
            int n = s.getLocalPort();
            String h = "127.0.0.1", c = "/tmp/smskin";
            disco.put("/res/ui/a/b.png", nueva);
            error(() -> Pantalla.preparar(h, n, p, c, "7"), "for version v29", "otra version");
            exigir(!disco.containsKey(c + "/c." + sha(nueva).substring(0, 16)), "no sube nada a otra version");
            disco.put("/res/ui/a/b.png", era);
            estropea = true;
            error(() -> Pantalla.preparar(h, n, p, c, "7"), "did not arrive", "subida rota");
            estropea = false;
            String q = c + "/c." + sha(nueva).substring(0, 16), v = c + "/v." + sha(nueva).substring(0, 16);
            exigir(!disco.containsKey(v), "lo roto no se da por bueno");
            Pantalla.preparar(h, n, p, c, null);
            exigir(Arrays.equals(disco.get(q), nueva) && disco.containsKey(v) && disco.containsKey(c + "/base.v29") && !disco.containsKey(c + "/pon.null"), "adelantada");
            estropea = true; // si volviera a subirla, fallaria
            Pantalla.preparar(h, n, p, c, "8");
            estropea = false;
            exigir(Arrays.equals(disco.get(q), nueva) && disco.containsKey(c + "/pon.8"), "no sube dos veces lo mismo");
            disco.put("/res/ui/a/b.png", nueva);
            Pantalla.preparar(h, n, p, c, "9"); // con una skin ya puesta
            Pantalla.lanzar(h, n, c, "9");
            exigir(ejecutado.contains("pon.9"), "lanzada");
            falla = true;
            error(() -> Pantalla.lanzar(h, n, c, "10"), "did not start", "no arranca");
        }
        guion(p);
        if (a.length > 0) {
            int n = 0;
            for (File f : new File(a[0]).listFiles((d, q) -> q.endsWith(".zip"))) {
                Piel q = Piel.leer(Files.readAllBytes(f.toPath()), Piel.clave(Piel.CLAVE));
                exigir(f.getName().equals(q.id + ".zip") && q.fotos.size() == (q.arranque ? 1 : 2), f.getName());
                if (!q.arranque) guion(q);
                if (q.archivos.containsKey("program")) exigir(Marcha.actualiza(q.archivos.get("program").datos).equals("no"), "actualizaciones apagadas en " + q.id);
                n++;
            }
            System.out.println("paquetes de verdad: " + n);
        }
        System.out.println("PielTest: correcto");
    }

    static void marchas() throws Exception {
        String s = "\n000 001 057";
        exigir(Marcha.parado(s.repeat(6) + "\n.") == Boolean.TRUE && Marcha.parado("000 000 100\n".repeat(6)) == Boolean.TRUE, "aparcado");
        exigir(Marcha.parado(s.repeat(5) + "\n003 001 057") == Boolean.FALSE && Marcha.parado("000 004 057\n".repeat(6)) == Boolean.FALSE && Marcha.parado("000 002 057\n".repeat(6)) == Boolean.FALSE, "no aparcado");
        exigir(Marcha.parado(".") == null && Marcha.parado(s.repeat(5)) == null && Marcha.parado("000 001 000\n".repeat(6)) == null && Marcha.parado("000 001 255\n".repeat(6)) == null, "no se sabe");
        try (ServerSocket s1 = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Thread t = new Thread(() -> { while (true) try (Socket c = s1.accept()) { atiende(c); } catch (EOFException | SocketException e) { if (s1.isClosed()) return; } catch (Exception e) { e.printStackTrace(); } });
            t.setDaemon(true);
            t.start();
            int n = s1.getLocalPort();
            Marcha.aparcado("127.0.0.1", n, "/tmp/smskin");
            Marcha.aparcado("127.0.0.1", n, "/tmp/smskin");
            marcha = "012 004 057";
            error(() -> Marcha.aparcado("127.0.0.1", n, "/tmp/smskin"), "Park the car", "en marcha");
            marcha = "000 001 000";
            error(() -> Marcha.aparcado("127.0.0.1", n, "/tmp/smskin"), "does not say", "sin datos");
            marcha = "000 001 057";
        }
        disco.clear();
        // el guion de verdad, con un /proc y un lector de mentira
        Path d = Files.createTempDirectory("marcha");
        Files.createDirectories(d.resolve("proc/12"));
        Files.write(d.resolve("proc/12/maps"), "b6a00000-b6b00000 rw-p 0 0 7 /res/lib/libzkgui.so\nb5f31000-b6a00000 r-xp 00000000 00:0d 77 /res/lib/libzkgui.so\n".getBytes());
        Files.write(d.resolve("m.1"), "#!/bin/sh\necho \"$1 $2\"\n".getBytes());
        d.resolve("m.1").toFile().setExecutable(true);
        Process p = new ProcessBuilder("sh", "-c", Marcha.orden(d + "/m.1").replace("/proc/", d + "/proc/")).start();
        String sale = new String(p.getInputStream().readAllBytes());
        exigir(sale.equals(d + "/proc/12/mem b5f31000\n.\n"), "guion de la marcha: " + sale);
        exigir(Datos.falta("power cruise map", "Road.").size() == 2 && Datos.falta("power temps charge cruise cams", "").size() == 4 && !Datos.distinto("power").isEmpty() && Datos.distinto("map").isEmpty(), "datos");
    }

    /** Imagen de arranque: solo sobre un bloque conocido, aparcado, con vuelta atras. El escritor de la pantalla simulada puede fallar. */
    static void arranque(KeyPair k) throws Exception {
        byte[] todo = new byte[262144], w = new byte[800];
        new Random(5).nextBytes(todo);
        new Random(6).nextBytes(w);
        byte[] a = Arrays.copyOf(todo, 65536), b = a.clone(), malo = a.clone();
        for (int i = 0xadf8; i < 0xe000; i++) b[i] ^= 0x55;
        b[0x190] ^= 1;
        malo[0x2000] ^= 1;
        String t = "screenmate-plus-skin 3\nid roja\nversion 1\nbase v29\ntitle Una\nabout Dos\nknown " + sha(a) + "\nknown " + sha(b) + "\nfile 65536 " + sha(b) + " boot\nfile 800 " + sha(w) + " writer\n";
        Piel p = Piel.leer(zip(t, k, "f/boot", b, "f/writer", w), k.getPublic());
        exigir(p.arranque, "arranque");
        rechaza(zip(t.replace("known " + sha(b) + "\n", ""), k, "f/boot", b, "f/writer", w), k, "bloque que no esta entre los conocidos");
        rechaza(zip(t.replace("skin 3", "skin 2"), k, "f/boot", b, "f/writer", w), k, "arranque en el formato 2");
        rechaza(zip(t.replace("skin 3", "skin 1"), k, "f/boot", b, "f/writer", w), k, "arranque en el formato 1");
        rechaza(zip(t.replace(" writer", " a/b.png"), k, "f/boot", b, "f/a/b.png", w), k, "arranque sin escritor");
        exigir(Bloque.compatible(todo, b) && !Bloque.compatible(todo, malo), "lo que enciende no cambia");
        try (ServerSocket s = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Thread h = new Thread(() -> { while (true) try (Socket c = s.accept()) { if (++visitas % 3 == 1) { c.setSoLinger(true, 0); continue; } atiende(c); } catch (EOFException | SocketException e) { if (s.isClosed()) return; } catch (Exception e) { e.printStackTrace(); } });
            h.setDaemon(true);
            h.start();
            int n = s.getLocalPort();
            String l = "127.0.0.1", f = "/dev/mtd/mtd4ro";
            disco.put(f, todo.clone());
            error(() -> Bloque.poner(l, n, p, () -> { throw new IOException("Park"); }), "Park", "sin aparcar");
            int[] veces = {0};
            error(() -> Bloque.poner(l, n, p, () -> { if (veces[0]++ > 0) throw new IOException("Park"); }), "Park", "se quita la P a medias");
            exigir(Arrays.equals(disco.get(f), todo), "sin P no graba");
            graba = 1;
            error(() -> Bloque.poner(l, n, p, () -> {}), "still there", "falla y repone");
            graba = 2;
            error(() -> Bloque.poner(l, n, p, () -> {}), "IMPORTANT", "falla del todo");
            byte[] raro = todo.clone();
            raro[9] ^= 1;
            disco.put(f, raro);
            graba = 0;
            error(() -> Bloque.poner(l, n, p, () -> {}), "don't know", "bloque desconocido");
            exigir(Arrays.equals(disco.get(f), raro), "no toca lo desconocido");
            disco.put(f, todo.clone());
            Bloque.poner(l, n, p, () -> {});
            byte[] q = disco.get(f);
            exigir(Arrays.equals(Arrays.copyOf(q, 65536), b) && Arrays.equals(Arrays.copyOfRange(q, 65536, 262144), Arrays.copyOfRange(todo, 65536, 262144)), "grabada");
            exigir(Bloque.actual(l, n).equals(sha(b)), "huella de la que lleva");
            grabadas = 0;
            Bloque.poner(l, n, p, () -> {});
            exigir(grabadas == 0, "la misma no se graba otra vez");
        }
        // El guion de verdad, con un escritor que falla la primera vez: repone el anterior.
        Path d = Files.createTempDirectory("bloque");
        Files.write(d.resolve("w"), ("#!/bin/sh\necho \"$@\" >> " + d + "/log\ncase \"$2\" in */n) exit 3;; esac\n").getBytes());
        d.resolve("w").toFile().setExecutable(true);
        Files.write(d.resolve("g"), Bloque.orden(d.toString()).getBytes());
        new ProcessBuilder("sh", d + "/g").inheritIO().start().waitFor();
        exigir(new String(Files.readAllBytes(d.resolve("fin"))).trim().equals("mal 3 0") && new String(Files.readAllBytes(d.resolve("log"))).equals("/dev/mtd/mtd4 " + d + "/n 0\n/dev/mtd/mtd4 " + d + "/a 0\n"), "guion del bloque");
    }

    static volatile int graba, grabadas;

    /** El guion de la pantalla, ejecutado con ordenes de mentira: buena, montaje fallido, programa caido y nadie contesta. */
    static void guion(Piel p) throws Exception {
        for (String caso : new String[] {"bien", "monta", "cae", "congela"}) {
            Path d = Files.createTempDirectory("piel");
            String s = p.orden(d.toString(), "5").replace("/proc/", d + "/proc/").replace("ping -c 90", "espera");
            Files.createDirectories(d.resolve("proc/12"));
            Files.write(d.resolve("proc/12/comm"), "zkgui_ui\n".getBytes());
            Files.write(d.resolve("proc/12/maps"), (caso.equals("congela") ? "b6f r-xp /lib/libc.so\n" : "b6f r-xp /lib/libc.so\nb60 r-xp 0 00:0d 77 /res/lib/libzkgui.so\n").getBytes());
            Files.createDirectories(d.resolve("proc/13"));
            Files.write(d.resolve("proc/13/comm"), "obst\n".getBytes());
            Files.write(d.resolve("proc/mounts"), "/dev/a /res x\n/dev/b /data x\ntmpfs /res/ui/a/b.png x\ntmpfs /data/preferences.json x\ntmpfs /data/sm/otro x\n".getBytes());
            Files.write(d.resolve("4.0"), new byte[9]);
            Set<String> suyos = new TreeSet<>();
            for (Map.Entry<String, Piel.Pieza> x : p.archivos.entrySet()) suyos.add(Piel.nombre(x.getKey(), x.getValue()));
            boolean programa = p.archivos.containsKey("program");
            for (String x : suyos) { Files.write(d.resolve(x), new byte[9]); Files.write(d.resolve("v." + x.substring(2)), new byte[1]); }
            for (String x : new String[] {"c.viejo", "v.viejo", "p.grande", "v.grande"}) Files.write(d.resolve(x), new byte[1]);
            String f = "L=" + d + "/log\nkill() { echo \"kill $2\" >> $L; }\nchmod() { :; }\nping() { :; }\nreboot() { echo reboot >> $L; }\n"
                    + "espera() { i=0; while [ $i -lt 40 ] && [ ! -f " + d + "/sigue ]; do /bin/sleep 0.05; i=$((i+1)); done; }\n"
                    + "umount() { echo \"umount $1\" >> $L; return 1; }\nmount() { echo \"mount $3 $4\" >> $L; " + (caso.equals("monta") ? "return 1" : "return 0") + "; }\n"
                    + "setprop() { echo \"$1 $2\" >> $L; " + (caso.equals("cae") ? "[ $1 = ctl.start ] && echo otro > " + d + "/proc/12/comm; " : "") + "return 0; }\n";
            Files.write(d.resolve("g.sh"), (f + s).getBytes());
            new ProcessBuilder("sh", d + "/g.sh").inheritIO().start().waitFor();
            boolean fin = Files.exists(d.resolve("fin.5")), mal = Files.exists(d.resolve("mal.5"));
            String antes = new String(Files.readAllBytes(d.resolve("log")));
            Files.write(d.resolve("sigue"), new byte[0]);
            Thread.sleep(250);
            String log = new String(Files.readAllBytes(d.resolve("log")));
            exigir(fin == caso.equals("bien") && mal != fin && Files.exists(d.resolve("ok.5")) == fin, caso + ": marcas");
            exigir(log.contains("reboot") == !caso.equals("bien"), caso + ": reinicio");
            exigir(antes.contains("reboot") == mal, caso + ": reinicio inmediato");
            if (fin) exigir(antes.contains("kill 13") && !antes.contains("kill 12") && antes.contains("umount /res/ui/a/b.png") && antes.contains("umount /data/preferences.json")
                    && !antes.contains("umount /res\n") && !antes.contains("umount /data\n") && !antes.contains("otro"), caso + ": solo quita lo suyo");
            for (String x : suyos) exigir(Files.exists(d.resolve(x)) && Files.exists(d.resolve("v." + x.substring(2))), caso + ": borra lo suyo");
            for (String x : new String[] {"4.0", "c.viejo", "v.viejo"}) exigir(Files.exists(d.resolve(x)) != fin, caso + ": limpieza de " + x);
            for (String x : new String[] {"p.grande", "v.grande"}) exigir(Files.exists(d.resolve(x)) != (fin && programa), caso + ": limpieza de " + x);
            if (fin) exigir(antes.indexOf("ctl.stop") < antes.indexOf("umount") && antes.lastIndexOf("mount ") < antes.indexOf("ctl.start")
                    && antes.split("\nmount ").length - 1 == p.archivos.size(), caso + ": orden");
        }
    }

    interface T { void haz() throws Exception; }

    static void error(T t, String dice, String que) throws Exception {
        try { t.haz(); } catch (IOException e) { exigir(e.getMessage().contains(dice), que + ": " + e.getMessage()); return; }
        throw new AssertionError(que);
    }

    static void rechaza(byte[] z, KeyPair k, String que) {
        try { Piel.leer(z, k.getPublic()); } catch (Exception e) { return; }
        throw new AssertionError("aceptado: " + que);
    }

    static byte[] zip(String m, KeyPair k, Object... f) throws Exception {
        Signature s = Signature.getInstance("SHA256withRSA");
        s.initSign(k.getPrivate());
        s.update(m.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        try (ZipOutputStream z = new ZipOutputStream(o)) {
            z.putNextEntry(new ZipEntry("skin.txt")); z.write(m.getBytes(StandardCharsets.UTF_8));
            z.putNextEntry(new ZipEntry("firma")); z.write(s.sign());
            for (int i = 0; i < f.length; i += 2) { z.putNextEntry(new ZipEntry((String) f[i])); z.write((byte[]) f[i + 1]); }
        }
        return o.toByteArray();
    }

    static String sha(byte[] b) throws Exception {
        StringBuilder h = new StringBuilder();
        for (byte y : MessageDigest.getInstance("SHA-256").digest(b)) h.append(String.format("%02x", y));
        return h.toString();
    }

    static void exigir(boolean ok, String que) { if (!ok) throw new AssertionError(que); }

    // ---- la pantalla simulada: un adbd minimo, de una conexion cada vez
    static DataInputStream in; static OutputStream out; static byte[] d; static int arg0;

    static int lee() throws IOException {
        byte[] h = new byte[24]; in.readFully(h); ByteBuffer t = ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN);
        int c = t.getInt(); arg0 = t.getInt(); d = new byte[t.getInt(12)]; in.readFully(d); return c;
    }

    static void manda(int c, byte[] x) throws IOException {
        int s = 0; for (byte y : x) s += y & 255;
        out.write(ByteBuffer.allocate(24 + x.length).order(ByteOrder.LITTLE_ENDIAN).putInt(c).putInt(9).putInt(1).putInt(x.length).putInt(s).putInt(~c).put(x).array()); out.flush();
    }

    static byte[] cab(String id, int n, byte[] x) { return ByteBuffer.allocate(8 + x.length).order(ByteOrder.LITTLE_ENDIAN).put(id.getBytes()).putInt(n).put(x).array(); }

    static void dice(byte[] x) throws IOException {
        for (int o = 0; o < x.length; o += 3000) { manda(0x45545257, Arrays.copyOfRange(x, o, Math.min(x.length, o + 3000))); exigir(lee() == 0x59414b4f, "ok del cliente"); }
    }

    static ByteArrayOutputStream cola = new ByteArrayOutputStream();

    static byte[] toma(int n) throws IOException {
        while (cola.size() < n) { exigir(lee() == 0x45545257, "datos del cliente"); cola.write(d); manda(0x59414b4f, new byte[0]); }
        byte[] b = cola.toByteArray(); cola.reset(); cola.write(b, n, b.length - n); return Arrays.copyOf(b, n);
    }

    static void atiende(Socket c) throws Exception {
        in = new DataInputStream(new BufferedInputStream(c.getInputStream())); out = c.getOutputStream(); cola.reset();
        lee(); manda(0x4e584e43, "device::\0".getBytes()); lee(); String q = new String(d).replace("\0", ""); manda(0x59414b4f, new byte[0]);
        if (q.startsWith("shell:")) {
            String r = "";
            if (q.contains("mv /tmp/smskin/t.")) {
                for (String o : q.substring(6).split("; ")) if (o.startsWith("mv ")) { String[] x = o.split(" "); disco.put(x[2], disco.remove(x[1])); disco.put(x[6], new byte[0]); }
                r = "ya\r\n";
            } else if (q.contains("echo zkgui")) r = "zkgui\r\n";
            else if (q.contains("echo lector")) { for (String k : disco.keySet()) if (k.startsWith("/tmp/smskin/m.")) r = "lector\r\n"; r += ".\r\n"; }
            else if (q.contains("/t.marcha ")) { String[] x = q.substring(q.indexOf("mv ")).split(" "); disco.put(x[2], disco.remove(x[1])); r = "ya\r\n"; }
            else if (q.contains("/mem ${a")) r = (marcha + "\r\n").repeat(6) + ".\r\n";
            else if (q.contains("/tmp/sm/b5")) r = enlace + "\r\n";
            else if (q.contains("/smskin/puesta")) r = "v=" + puesta + "\r\n";
            else if (q.contains("; ls ")) { StringBuilder b = new StringBuilder(); for (String k : disco.keySet()) if (k.startsWith("/tmp/smskin/")) b.append(k.substring(12)).append("\r\n"); r = b + ".\r\n"; }
            else if (q.contains("/pon.")) { ejecutado = q; byte[] g = disco.get(q.replaceAll(".*(/tmp/smskin/pon[.][0-9]+).*", "$1")); if (g != null) puesta = new String(g).replaceAll("(?s).*echo ([a-z0-9]+) > .P/puesta.*", "$1"); r = "ya\r\n"; }
            else if (q.contains("/fin.")) r = falla ? "mal\r\n.\r\n" : "fin\r\n.\r\n";
            if (q.contains("/smarranque/o")) {
                grabadas++;
                byte[] z = disco.get("/dev/mtd/mtd4ro").clone(), n = disco.get("/tmp/smarranque/n");
                if (graba == 0) System.arraycopy(n, 0, z, 0, n.length);
                if (graba == 2) Arrays.fill(z, 0, 4096, (byte) -1);
                disco.put("/dev/mtd/mtd4ro", z);
                r = "ya\r\n";
            } else if (q.contains("/smarranque/fin") && q.contains("read r")) r = graba == 0 ? "r=bien\r\n" : "r=mal 3 0\r\n";
            dice(r.getBytes()); manda(0x45534c43, new byte[0]); return;
        }
        while (true) {
            byte[] h = toma(8); String id = new String(h, 0, 4); int n = ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN).getInt(4); String r = new String(toma(n));
            if (id.equals("RECV")) {
                byte[] f = disco.get(r);
                if (f == null) { dice(cab("FAIL", 2, "no".getBytes())); continue; }
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                for (int i = 0; i < f.length; i += 5000) { byte[] x = Arrays.copyOfRange(f, i, Math.min(f.length, i + 5000)); o.write(cab("DATA", x.length, x)); }
                o.write(cab("DONE", 0, new byte[0])); dice(o.toByteArray());
            } else {
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                while (true) { h = toma(8); if (new String(h, 0, 4).equals("DONE")) break; o.write(toma(ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN).getInt(4))); }
                byte[] f = o.toByteArray(); if (estropea && f.length > 100) f[50] ^= 1;
                disco.put(r.substring(0, r.lastIndexOf(',')), f); dice(cab("OKAY", 0, new byte[0]));
            }
        }
    }
}
