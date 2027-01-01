package es.screenmate.skins;

import android.content.Context;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.KeyFactory;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.spec.PKCS8EncodedKeySpec;
import javax.crypto.Cipher;

/** Cliente adb minimo: ejecuta una orden en el adbd del propio aparato (127.0.0.1:5555). */
final class Adb implements AutoCloseable {
    private static final int CNXN = 0x4e584e43, AUTH = 0x48545541, OPEN = 0x4e45504f,
            OKAY = 0x59414b4f, WRTE = 0x45545257, CLSE = 0x45534c43;
    private static final int MAX = 256 * 1024;
    // DigestInfo de SHA-1: adb firma el reto de 20 bytes como si fuera un hash ya calculado.
    private static final byte[] PREFIJO = {0x30, 0x21, 0x30, 0x09, 0x06, 0x05, 0x2b, 0x0e, 0x03,
            0x02, 0x1a, 0x05, 0x00, 0x04, 0x14};

    private final Socket socket = new Socket();
    private final DataInputStream in;
    private final OutputStream out;
    private int siguienteId = 1;

    static final class Mensaje {
        int cmd, a, b;
        byte[] datos;
    }

    Adb(Context c) throws Exception {
        this("127.0.0.1", 5555, clave(c.getFilesDir()));
    }

    Adb(String host, int puerto, RSAPrivateCrtKey clave) throws Exception {
        try {
            socket.connect(new InetSocketAddress(host, puerto), 3000);
            socket.setSoTimeout(120000); // da tiempo a aceptar el aviso: si se corta antes, Android deja de avisar hasta reiniciar
            in = new DataInputStream(socket.getInputStream());
            out = socket.getOutputStream();
            enviar(CNXN, 0x01000000, MAX, "host::displayskins\0".getBytes(StandardCharsets.UTF_8));
            boolean firmado = false, claveEnviada = false;
            while (true) {
                Mensaje m = leer();
                if (m.cmd == CNXN) break;
                if (m.cmd != AUTH || m.a != 1) throw new IOException("Unexpected reply from adb");
                if (!firmado) {
                    enviar(AUTH, 2, 0, firmar(clave, m.datos));
                    firmado = true;
                } else if (!claveEnviada) {
                    enviar(AUTH, 3, 0, clavePublica(clave));
                    claveEnviada = true;
                } else {
                    throw new IOException("Screenmate rejected the key");
                }
            }
            socket.setSoTimeout(180000); // subir una skin recien arrancado todo puede pasar del minuto
        } catch (Exception e) {
            socket.close();
            throw e;
        }
    }

    /** Ejecuta la orden y devuelve su salida (stdout y stderr juntos). */
    String sh(String orden) throws IOException {
        int id = siguienteId++;
        enviar(OPEN, id, 0, ("shell:" + orden + "\0").getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        int remoto = 0;
        while (true) {
            Mensaje m = leer();
            if (m.b != id) continue; // cierre atrasado de una orden anterior
            if (m.cmd == OKAY) {
                remoto = m.a;
            } else if (m.cmd == WRTE) {
                remoto = m.a;
                salida.write(m.datos);
                enviar(OKAY, id, remoto, new byte[0]);
            } else if (m.cmd == CLSE) {
                if (remoto == 0) throw new IOException("adb did not accept the command");
                enviar(CLSE, id, remoto, new byte[0]);
                return salida.toString("UTF-8").trim();
            }
        }
    }

    @Override public void close() throws IOException {
        socket.close();
    }

    private void enviar(int cmd, int a, int b, byte[] d) throws IOException {
        int suma = 0;
        for (byte x : d) suma += x & 0xff;
        ByteBuffer t = ByteBuffer.allocate(24 + d.length).order(ByteOrder.LITTLE_ENDIAN);
        t.putInt(cmd).putInt(a).putInt(b).putInt(d.length).putInt(suma).putInt(~cmd).put(d);
        out.write(t.array());
        out.flush();
    }

    private Mensaje leer() throws IOException {
        byte[] cab = new byte[24];
        in.readFully(cab);
        ByteBuffer t = ByteBuffer.wrap(cab).order(ByteOrder.LITTLE_ENDIAN);
        Mensaje m = new Mensaje();
        m.cmd = t.getInt();
        m.a = t.getInt();
        m.b = t.getInt();
        int largo = t.getInt();
        t.getInt();
        if (t.getInt() != ~m.cmd || largo < 0 || largo > 1024 * 1024) {
            throw new IOException("Port 5555 is not speaking adb");
        }
        m.datos = new byte[largo];
        in.readFully(m.datos);
        return m;
    }

    static byte[] firmar(RSAPrivateCrtKey k, byte[] reto) throws Exception {
        Cipher c = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        c.init(Cipher.ENCRYPT_MODE, k);
        c.update(PREFIJO);
        return c.doFinal(reto);
    }

    /** Clave publica en el formato propio de adb (n0inv, n y R^2 en palabras de 32 bits). */
    static byte[] clavePublica(RSAPrivateCrtKey k) {
        BigInteger n = k.getModulus(), r32 = BigInteger.ONE.shiftLeft(32);
        ByteBuffer t = ByteBuffer.allocate(4 + 4 + 256 + 256 + 4).order(ByteOrder.LITTLE_ENDIAN);
        t.putInt(64);
        t.putInt(r32.subtract(n.mod(r32).modInverse(r32)).intValue());
        t.put(alReves(n));
        t.put(alReves(BigInteger.ONE.shiftLeft(4096).mod(n)));
        t.putInt(k.getPublicExponent().intValue());
        return (Base64.encodeToString(t.array(), Base64.NO_WRAP) + " display-skins@screenmate\0")
                .getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] alReves(BigInteger v) {
        byte[] g = v.toByteArray(), r = new byte[256];
        for (int i = 0; i < 256 && i < g.length; i++) r[i] = g[g.length - 1 - i];
        return r;
    }

    static synchronized RSAPrivateCrtKey clave(File carpeta) throws Exception {
        File f = new File(carpeta, "adb.key");
        if (!f.exists()) {
            KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
            g.initialize(2048);
            File tmp = new File(carpeta, "adb.key.tmp");
            Files.write(tmp.toPath(), g.generateKeyPair().getPrivate().getEncoded());
            if (!tmp.renameTo(f)) throw new IOException("Could not save the key");
        }
        return (RSAPrivateCrtKey) KeyFactory.getInstance("RSA")
                .generatePrivate(new PKCS8EncodedKeySpec(Files.readAllBytes(f.toPath())));
    }
}
