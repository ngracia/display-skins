package es.screenmate.skins;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.RouteInfo;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** La app en un movil: sin root y sin Screenmate. Busca la pantalla en la wifi del movil y le habla directamente. */
final class Movil {
    private static final String NO_ESTA = "Display not found. Turn it on, connect the phone to its Wi-Fi (or both to the same one) and tap Find display";
    private static volatile String encontrada = "";

    private Movil() {}

    static File carpeta(Context c) { return new File(c.getFilesDir(), "skins"); }

    /** De una en una, como en el Screenmate. */
    static synchronized String pieles(Context c, String orden) throws Exception {
        Pieles.COPIA = carpeta(c);
        Pieles.COPIA.mkdirs();
        Pantalla.SIN = NO_ESTA;
        String[] a = orden.split(" ");
        if (a[0].equals("buscar")) return buscar(c, true);
        if (!a[0].equals("lista")) {
            if (encontrada.isEmpty()) buscar(c, false);
            Pieles.PANTALLA = encontrada;
            Pieles.parado = () -> Marcha.aparcado(encontrada, 5555, Pieles.CARPETA);
        }
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        try {
            String r = Pieles.hacer(a, new PrintStream(o, true, "UTF-8"));
            return o.toString("UTF-8") + r;
        } catch (IOException e) {
            if (NO_ESTA.equals(e.getMessage())) encontrada = ""; // puede haber cambiado de red
            throw e;
        }
    }

    /** Sin buscar a fondo solo se prueba donde estuvo la ultima vez y el router de la wifi, que en la red propia de la pantalla es ella. */
    private static String buscar(Context c, boolean fondo) throws Exception {
        SharedPreferences p = c.getSharedPreferences("skins", Context.MODE_PRIVATE);
        ConnectivityManager cm = c.getSystemService(ConnectivityManager.class);
        encontrada = "";
        boolean wifi = false;
        for (Network n : cm.getAllNetworks()) {
            NetworkCapabilities t = cm.getNetworkCapabilities(n);
            LinkProperties l = cm.getLinkProperties(n);
            if (t == null || l == null || !t.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || t.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) continue;
            wifi = true;
            List<byte[]> mias = new ArrayList<>();
            for (LinkAddress a : l.getLinkAddresses()) if (a.getAddress() instanceof Inet4Address) mias.add(a.getAddress().getAddress());
            Set<String> antes = new LinkedHashSet<>(), resto = new LinkedHashSet<>();
            String ultima = p.getString("pantalla", "");
            for (byte[] m : mias) for (int i = 1; i < 255; i++) if (i != (m[3] & 255)) {
                String h = (m[0] & 255) + "." + (m[1] & 255) + "." + (m[2] & 255) + "." + i;
                if (h.equals(ultima)) antes.add(h); // solo si es de esta red
                else resto.add(h);
            }
            for (RouteInfo r : l.getRoutes()) if (r.getGateway() instanceof Inet4Address && !r.getGateway().isAnyLocalAddress()) antes.add(r.getGateway().getHostAddress());
            InetAddress d = android.os.Build.VERSION.SDK_INT < 30 ? null : l.getDhcpServerAddress();
            if (d != null) antes.add(d.getHostAddress());
            resto.removeAll(antes);
            Pantalla.red = () -> n.getSocketFactory().createSocket();
            String h = mirar(n, antes);
            if (h.isEmpty() && fondo) h = mirar(n, resto);
            if (h.isEmpty()) continue;
            encontrada = h;
            p.edit().putString("pantalla", h).apply();
            return h;
        }
        throw new IOException(wifi ? NO_ESTA : "Connect the phone to the same Wi-Fi as the display and tap Find display");
    }

    /** De las que escuchan en el puerto, la primera que no pide clave y lleva el programa de estas pantallas. */
    private static String mirar(Network n, Set<String> hosts) throws Exception {
        if (hosts.isEmpty()) return "";
        ExecutorService e = Executors.newFixedThreadPool(Math.min(48, hosts.size()));
        try {
            List<Future<String>> l = new ArrayList<>();
            for (String h : hosts) l.add(e.submit(() -> {
                try (Socket s = n.getSocketFactory().createSocket()) {
                    s.connect(new InetSocketAddress(h, 5555), 900);
                    return h;
                } catch (IOException x) {
                    return "";
                }
            }));
            for (Future<String> f : l) {
                String h = f.get();
                if (!h.isEmpty() && es(h)) return h;
            }
            return "";
        } finally {
            e.shutdownNow();
        }
    }

    private static boolean es(String h) {
        try (Pantalla p = new Pantalla(h, 5555, 4, 4000)) {
            return p.sh("[ -f /res/lib/libzkgui.so ] && echo zkgui").equals("zkgui");
        } catch (Exception e) {
            return false;
        }
    }
}
