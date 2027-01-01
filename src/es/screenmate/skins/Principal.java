package es.screenmate.skins;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Las skins de la pantalla del volante, todas a la vista. Vale en el Screenmate y en un movil (Root decide como se llega a la pantalla). Tocar una la enseña en grande; ponerla la cambia al momento. */
public final class Principal extends Activity {
    private static final int FONDO = 0xFF101114, TARJETA = 0xFF1C1E23, TEXTO = 0xFFF2F3F5, SUAVE = 0xFF9DA3AD, AZUL = 0xFF3E6AE1, GRIS = 0xFF3A3D45, ROJO = 0xFFFF6B60;
    private static final List<String> CONOCIDAS = java.util.Arrays.asList("cuadros", "noche", "pista", "zen", "gt", "grafito", "esemoderno", "eseclasico", "horizonte", "warp", "mapa", "pulso");

    private interface Tarea { String hacer() throws Exception; }

    private interface Fin { void hecho(String r, Exception e); }

    private final ExecutorService cola = Executors.newSingleThreadExecutor(), fotos = Executors.newSingleThreadExecutor();
    private boolean ocupada;
    /** La que se esta viendo en grande, o vacio. */
    private volatile String mirando = "";
    /** id.version de las que aun no se han abierto. */
    private final java.util.Set<String> nuevas = new java.util.HashSet<>();
    private final List<View> botones = new ArrayList<>();
    /** id, titulo, descripcion, version, datos que necesita y que se ve sin mapa. */
    private final List<String[]> skins = new ArrayList<>();
    /** Las imagenes de arranque, igual que las skins. */
    private final List<String[]> arranques = new ArrayList<>();
    private final View[] pestanas = new View[2];
    private View quitar, encontrar;
    private boolean verArranques;
    private String arrancada = "";
    private LinearLayout caja, lista;
    /** La que esta ahora en la pantalla, o vacio. */
    private String puesta = "";
    private TextView estado, aviso;
    private boolean movil;
    /** En un movil: si hay pantalla y si le llegan datos del Screenmate. */
    private String enlace = "";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(FONDO);
        getWindow().setNavigationBarColor(FONDO);
        movil = !Root.enScreenmate();
        caja = vertical();
        caja.setPadding(px(movil ? 16 : 24), px(20), px(movil ? 16 : 24), px(32));
        FrameLayout centro = new FrameLayout(this);
        centro.addView(caja, new FrameLayout.LayoutParams(ancho(), -2, Gravity.CENTER_HORIZONTAL));
        ScrollView s = new ScrollView(this);
        s.setBackgroundColor(FONDO);
        s.setFitsSystemWindows(true);
        s.addView(centro);
        setContentView(s);
        caja.addView(texto("Display Skins", 28, TEXTO, true));
        caja.addView(texto("Tap one to see it bigger and put it on the steering wheel display. The car must be parked.", 16, SUAVE, false));
        if (movil) {
            aviso = texto("", 15, TEXTO, false);
            aviso.setPadding(px(14), px(12), px(14), px(12));
            aviso.setBackground(fondo(TARJETA, 16));
            aviso.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-1, -2);
            l.topMargin = px(10);
            caja.addView(aviso, l);
            encontrar = boton("Find display", AZUL, this::buscar);
            ((LinearLayout.LayoutParams) encontrar.getLayoutParams()).topMargin = px(10);
            caja.addView(encontrar);
            avisar("");
        }
        LinearLayout fila = new LinearLayout(this);
        fila.setPadding(0, px(10), 0, 0);
        pestanas[0] = boton("Skins", AZUL, () -> seccion(false));
        pestanas[1] = boton("Startup images", GRIS, () -> seccion(true));
        quitar = boton("Back to the usual look", GRIS, this::quitar);
        View nuevasMirar = boton("Check for new ones", GRIS, this::cargar);
        View[] vs = {pestanas[0], pestanas[1], nuevasMirar, quitar, boton("Display updates", GRIS, this::actualizaciones)};
        for (int i = 0; i < vs.length; i++) {
            if (i > 0) ((LinearLayout.LayoutParams) vs[i].getLayoutParams()).leftMargin = px(i == 2 && !movil ? 40 : 12);
            fila.addView(vs[i]);
        }
        android.widget.HorizontalScrollView corre = new android.widget.HorizontalScrollView(this); // en media pantalla no caben
        corre.setHorizontalScrollBarEnabled(false);
        corre.addView(fila);
        caja.addView(corre);
        estado = texto("", 17, SUAVE, false);
        estado.setPadding(0, px(12), 0, 0);
        estado.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        caja.addView(estado);
        lista = vertical();
        caja.addView(lista);
        cargar();
    }

    @Override public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        caja.getLayoutParams().width = ancho();
        caja.requestLayout();
        pintar();
    }

    @Override protected void onDestroy() {
        cola.shutdown();
        fotos.shutdownNow();
        super.onDestroy();
    }

    private int ancho() { return Math.min(getResources().getDisplayMetrics().widthPixels, px(1280)); }

    private void decir(String t, int color) {
        estado.setText(t);
        estado.setTextColor(color);
    }

    private void cargar() {
        decir("Looking for skins…", SUAVE);
        lanzar(() -> Root.pieles(this, "lista"), (r, e) -> {
            if (e != null) {
                decir(e.getMessage(), ROJO);
                return;
            }
            skins.clear();
            arranques.clear();
            String aviso = "";
            for (String l : r.split("\n")) {
                String[] x = l.split("\t");
                if ((l.startsWith("skin=") || l.startsWith("boot=")) && x.length == 6) {
                    (l.startsWith("boot=") ? arranques : skins).add(new String[] {x[0].substring(5), x[2], x[3], x[1], x[4], x[5]});
                } else {
                    aviso = l.trim();
                }
            }
            mirarNuevas();
            pintar();
            int n = skins.size();
            decir(aviso.isEmpty() ? n + " skins, " + arranques.size() + " startup images" : n == 0 ? aviso : n + " skins, " + arranques.size() + " startup images. Could not look for new ones: " + aviso, SUAVE);
            if (movil) conectar("enlace");
            else mirar();
        });
    }

    /** Solo en un movil: lo que hay al otro lado y, con ello, que datos tendran las skins. */
    private void avisar(String e) {
        enlace = e;
        encontrar.setVisibility(e.equals("mal") ? View.VISIBLE : View.GONE);
        aviso.setText(e.equals("si") ? "Display found, with Screenmate connected to it: the skins show everything."
                : e.equals("no") ? "Display found, without Screenmate. Every skin works, but some data is not shown. Each skin says which."
                : e.equals("mal") ? "No display yet. Turn it on, connect this phone to the display's own Wi-Fi, or both to the same Wi-Fi, and tap Find display. You can look at the skins meanwhile."
                : "Looking for the display…");
    }

    private void buscar() {
        avisar("");
        conectar("buscar");
    }

    private void conectar(String como) {
        cola.execute(() -> {
            String r;
            try {
                if (como.equals("buscar")) Root.pieles(this, como);
                r = Root.pieles(this, "enlace").trim();
            } catch (Exception e) {
                android.util.Log.i("DisplaySkins", "display: " + e.getMessage());
                r = "mal";
            }
            String q = r;
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                avisar(q);
                if (!q.equals("mal")) mirar();
                else marcar("");
            });
        });
    }

    /** Pregunta a la pantalla cual lleva puesta; si no contesta, no se marca ninguna. */
    private void mirar() {
        cola.execute(() -> {
            String id;
            try {
                id = Root.pieles(this, "puesta").trim();
            } catch (Exception e) {
                id = "";
            }
            String q = id;
            runOnUiThread(() -> marcar(q));
            try {
                String b = Root.pieles(this, "arrancada").trim();
                runOnUiThread(() -> {
                    arrancada = b;
                    if (verArranques) pintar();
                });
            } catch (Exception e) {
                android.util.Log.w("DisplaySkins", "startup image not read: " + e.getMessage());
            }
        });
    }

    private void seccion(boolean arranque) {
        verArranques = arranque;
        for (int i = 0; i < 2; i++) pestanas[i].setBackground(fondo((i == 1) == arranque ? AZUL : GRIS, 30));
        quitar.setVisibility(arranque ? View.GONE : View.VISIBLE);
        pintar();
    }

    private void marcar(String id) {
        if (id.equals(puesta)) return;
        puesta = id;
        pintar();
    }

    private void pintar() {
        if (isDestroyed()) return;
        lista.removeAllViews();
        int dp = Math.round(ancho() / getResources().getDisplayMetrics().density), columnas = dp >= 1100 ? 4 : dp >= 800 ? 3 : dp >= 520 ? 2 : 1;
        LinearLayout fila = null;
        List<String[]> ls = verArranques ? arranques : skins;
        for (int i = 0; i < ls.size() || i % columnas != 0; i++) {
            if (i % columnas == 0) {
                fila = new LinearLayout(this);
                lista.addView(fila, new LinearLayout.LayoutParams(-1, -2));
            }
            LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, -2, 1);
            l.topMargin = px(12);
            if (i % columnas > 0) l.leftMargin = px(12);
            fila.addView(i < ls.size() ? tarjeta(ls.get(i)) : new View(this), l);
        }
    }

    /** Nueva es la que aun no se ha abierto. Las doce primeras ya se conocian antes de haber esta marca. */
    private void mirarNuevas() {
        java.util.Set<String> v = getSharedPreferences("skins", MODE_PRIVATE).getStringSet("vistas", null);
        nuevas.clear();
        List<String[]> todas = new ArrayList<>(skins);
        todas.addAll(arranques);
        for (String[] k : todas) {
            String q = k[0] + "." + k[3];
            if (v == null ? !CONOCIDAS.contains(k[0]) : !v.contains(q)) nuevas.add(q);
        }
        skins.sort((a, b) -> Boolean.compare(nuevas.contains(b[0] + "." + b[3]), nuevas.contains(a[0] + "." + a[3])));
        guardarVistas();
    }

    private void guardarVistas() {
        java.util.Set<String> v = new java.util.HashSet<>();
        for (List<String[]> l : java.util.Arrays.asList(skins, arranques)) for (String[] k : l) if (!nuevas.contains(k[0] + "." + k[3])) v.add(k[0] + "." + k[3]);
        getSharedPreferences("skins", MODE_PRIVATE).edit().putStringSet("vistas", v).apply();
    }

    private View tarjeta(String[] k) {
        boolean arranque = arranques.contains(k), esta = k[0].equals(arranque ? arrancada : puesta);
        LinearLayout t = vertical();
        t.setPadding(px(10), px(10), px(10), px(8));
        RippleDrawable f = fondo(TARJETA, 16);
        if (esta) ((GradientDrawable) f.getDrawable(0)).setStroke(px(3), AZUL);
        t.setBackground(f);
        t.addView(foto(k, true, 2), new LinearLayout.LayoutParams(-1, -2));
        TextView n = texto(k[1], 18, TEXTO, true);
        n.setSingleLine(true);
        t.addView(n);
        boolean nueva = nuevas.contains(k[0] + "." + k[3]);
        String marca = esta ? arranque ? "In use" : "On the display now" : nueva ? "New" : " ";
        t.addView(texto(marca, 14, esta ? 0xFF8FB0FF : 0xFF5BD68A, true));
        t.setContentDescription(k[1] + (marca.equals(" ") ? "" : ", " + marca));
        t.setOnClickListener(v -> ver(k));
        return t;
    }

    private ImageView foto(String[] k, boolean noche, int reduce) {
        ImageView v = new ImageView(this) {
            /** La forma de la pantalla, 4 a 1, tambien mientras carga la foto. */
            @Override protected void onMeasure(int w, int h) {
                int a = MeasureSpec.getSize(w);
                setMeasuredDimension(a, a / 4);
            }
        };
        v.setContentDescription(k[1] + (noche ? ", night" : ", day"));
        fotos.execute(() -> {
            try {
                byte[] b = Root.foto(this, k[0], noche);
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inSampleSize = reduce;
                Bitmap m = BitmapFactory.decodeByteArray(b, 0, b.length, o);
                runOnUiThread(() -> v.setImageBitmap(m));
            } catch (Exception e) {
                android.util.Log.w("DisplaySkins", "skin photo " + k[0] + ": " + e.getMessage());
            }
        });
        return v;
    }

    /** La elegida en grande, de noche y de dia. */
    private void ver(String[] k) {
        if (ocupada) return;
        mirando = k[0];
        nuevas.remove(k[0] + "." + k[3]);
        guardarVistas();
        boolean arranque = arranques.contains(k);
        if (!arranque) cola.execute(() -> { // lo pesado se sube mientras se mira, para que aparezca nada mas pulsar
            try {
                if (k[0].equals(mirando)) Root.pieles(this, "adelantar " + k[0]);
            } catch (Exception e) {
                android.util.Log.w("DisplaySkins", "skin " + k[0] + " not ready yet: " + e.getMessage());
            }
        });
        LinearLayout t = vertical();
        t.setPadding(px(movil ? 16 : 24), px(20), px(movil ? 16 : 24), px(20));
        t.setBackground(fondo(TARJETA, 24));
        t.addView(texto(k[1], 26, TEXTO, true));
        t.addView(texto(k[2], 17, SUAVE, false));
        for (boolean noche : arranque ? new boolean[] {true} : new boolean[] {true, false}) {
            LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-1, -2);
            l.topMargin = px(10);
            t.addView(foto(k, noche, 1), l);
        }
        if (!arranque) datos(t, k);
        if (arranque) t.addView(texto("It is saved in the display and you will see it the next time it starts. Stay parked and don't switch the car off until it says it is done: a cut while saving could leave the display unable to start.", 16, 0xFFFFC46B, false));
        Dialog d = new Dialog(this, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        LinearLayout fila = new LinearLayout(this);
        boolean estrecho = ancho() < px(520);
        if (estrecho) fila.setOrientation(LinearLayout.VERTICAL);
        fila.setPadding(0, px(16), 0, 0);
        fila.addView(hacerBoton(arranque ? "Save it as startup image" : "Put it on the display", AZUL, () -> {
            d.dismiss();
            if (arranque) grabar(k[0], k[1]);
            else probar(k[0], k[1]);
        }));
        View cerrar = hacerBoton("Close", GRIS, d::dismiss);
        if (estrecho) {
            for (View v : new View[] {fila.getChildAt(0), cerrar}) v.getLayoutParams().width = -1;
            ((LinearLayout.LayoutParams) cerrar.getLayoutParams()).topMargin = px(10);
        } else ((LinearLayout.LayoutParams) cerrar.getLayoutParams()).leftMargin = px(14);
        fila.addView(cerrar);
        t.addView(fila);
        ScrollView s = new ScrollView(this);
        s.addView(t);
        d.setContentView(s);
        d.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        d.setOnDismissListener(x -> {
            mirando = "";
            pintar();
        });
        d.show();
        d.getWindow().setLayout(Math.min(ancho() - px(24), px(900)), -2);
    }

    /** Que se vera y que no si no hay Screenmate. */
    private void datos(LinearLayout t, String[] k) {
        boolean hay = !movil || enlace.equals("si");
        TextView a = texto("Without Screenmate and Screenmate Plus", 18, TEXTO, true);
        a.setPadding(0, px(14), 0, px(2));
        t.addView(a);
        if (hay) t.addView(texto("Screenmate is connected with Screenmate Plus, so you get everything. Without them:", 15, SUAVE, false));
        t.addView(texto("✓  " + Datos.siempre(), 15, 0xFF8FDDB0, false));
        String d = Datos.distinto(k[4]);
        if (!d.isEmpty()) t.addView(texto("≈  " + d, 15, 0xFFFFC46B, false));
        for (String f : Datos.falta(k[4], k[5])) t.addView(texto("✕  " + f, 15, SUAVE, false));
    }

    private void grabar(String id, String titulo) {
        decir("Saving " + titulo + "… Don't switch the car off.", 0xFFFFC46B);
        lanzar(() -> Root.pieles(this, "arranque " + id), (r, e) -> {
            decir(e == null ? "Done. " + titulo + " will show the next time the display starts." : e.getMessage(), e == null ? SUAVE : ROJO);
            if (e != null) return;
            arrancada = id;
            pintar();
        });
    }

    private void probar(String id, String titulo) {
        decir("Putting " + titulo + " on the display… Stay parked.", SUAVE);
        estado.requestRectangleOnScreen(new android.graphics.Rect(0, 0, 1, 1));
        lanzar(() -> Root.pieles(this, "probar " + id), (r, e) -> {
            decir(e == null ? titulo + " is on the display. It stays until the display turns off." + (movil && enlace.equals("no") ? " Without Screenmate some data is not shown." : "") : e.getMessage(), e == null ? SUAVE : ROJO);
            if (e == null) marcar(id);
        });
    }

    private void actualizaciones() {
        decir("Checking the display's own updates…", SUAVE);
        lanzar(() -> Root.pieles(this, "actualiza").trim(), (r, e) -> {
            boolean mal = e != null || r.equals("si");
            decir(e != null ? e.getMessage() : r.equals("no") ? "Automatic updates are off in this display: it cannot change its software over the Internet."
                    : r.equals("si") ? "This display can still update itself over the Internet, and an update would remove our software. Keep it off any Wi-Fi with Internet. This app cannot turn updates off yet."
                    : "This display has software we don't know, so we can't tell if it updates itself.", mal ? ROJO : SUAVE);
        });
    }

    private void quitar() {
        decir("Restarting the display…", SUAVE);
        lanzar(() -> Root.pieles(this, "quitar"), (r, e) -> {
            decir(e == null ? "The display restarts with its usual look." : e.getMessage(), e == null ? SUAVE : ROJO);
            if (e == null) marcar("");
        });
    }

    private void lanzar(Tarea t, Fin fin) {
        ocupada = true;
        for (View v : botones) v.setEnabled(false);
        cola.execute(() -> {
            String r = null;
            Exception error = null;
            try {
                r = t.hacer();
            } catch (Exception e) {
                error = e.getMessage() == null ? new Exception("Something went wrong. Try again") : e;
            }
            String res = r;
            Exception err = error;
            runOnUiThread(() -> {
                ocupada = false;
                if (isDestroyed()) return;
                for (View v : botones) v.setEnabled(true);
                fin.hecho(res, err);
            });
        });
    }

    private TextView boton(String t, int color, Runnable que) {
        TextView v = hacerBoton(t, color, que);
        botones.add(v);
        return v;
    }

    private TextView hacerBoton(String t, int color, Runnable que) {
        TextView v = texto(t, 18, Color.WHITE, true);
        v.setGravity(Gravity.CENTER);
        v.setPadding(px(28), 0, px(28), 0);
        v.setBackground(fondo(color, 30));
        v.setLayoutParams(new LinearLayout.LayoutParams(-2, px(60)));
        v.setOnClickListener(x -> que.run());
        return v;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private TextView texto(String t, int tam, int color, boolean negrita) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(tam);
        v.setTextColor(color);
        if (negrita) v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        v.setPadding(0, px(3), 0, px(3));
        return v;
    }

    private RippleDrawable fondo(int color, int radio) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(px(radio));
        return new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), g, null);
    }

    private int px(int dp) { return Math.round(dp * getResources().getDisplayMetrics().density); }
}
