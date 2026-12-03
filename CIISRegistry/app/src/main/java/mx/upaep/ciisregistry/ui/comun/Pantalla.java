package mx.upaep.ciisregistry.ui.comun;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Repo;

/**
 * Pantalla
 * --------
 * Clase base de todas las Activities de la app (excepto el splash y Registrar implementación).
 * Hace lo que antes hacía AppActivity con Compose:
 *  - Abre la base de datos (Repo.iniciar) y guarda al salir (Repo.guardar en onStop).
 *  - Si Android cerró la app en segundo plano, la sesión se perdió: regresa a la bienvenida.
 *  - Da una columna desplazable ("contenido") donde cada pantalla agrega sus vistas en construir().
 *
 * Las pantallas hijas escriben crear() en lugar de onCreate().
 */
public abstract class Pantalla extends AppCompatActivity {

    protected static final String CLAVE_PESTANA = "pestana";

    protected ScrollView scroll;
    protected LinearLayout contenido;
    protected int pestana = 0;

    private LinearLayout barraPestanas;
    private String[] nombresPestanas;

    // Ids para los campos que se crean desde Java (así Android recuerda lo escrito al girar el teléfono)
    private int sigId = 1;
    private boolean idsActivos = false;
    private boolean yaConstruida = false;

    @Override
    protected final void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        Repo.iniciar(getApplicationContext()); // carga lo que registró la coordinación
        if (requiereSesion() && Repo.getRol() == null) {
            Navegar.aBienvenida(this);
            return;
        }
        if (savedInstanceState != null) pestana = savedInstanceState.getInt(CLAVE_PESTANA, pestana);
        crear(savedInstanceState);
        if (savedInstanceState == null) abrirSiguiente(getIntent());
    }

    /** Aquí cada pantalla pone su layout (lo que normalmente va en onCreate). */
    protected abstract void crear(Bundle savedInstanceState);

    /** Las pantallas públicas (bienvenida, login…) regresan false. */
    protected boolean requiereSesion() {
        return true;
    }

    /** true: la pantalla se vuelve a dibujar cada vez que regresa (para ver datos nuevos). */
    protected boolean reconstruirAlVolver() {
        return false;
    }

    /** Agrega las vistas de la pantalla a la columna "c". */
    protected void construir(LinearLayout c) {
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (reconstruirAlVolver()) refrescar();
    }

    @Override
    protected void onStop() {
        super.onStop();
        Repo.guardar(); // p. ej. objetivos marcados en proyectos nuevos
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(CLAVE_PESTANA, pestana);
    }

    /* ==================== Layouts base ==================== */

    /** Layout "pantalla.xml": una columna desplazable. */
    protected void usarPantallaDesplazable() {
        setContentView(R.layout.pantalla);
        scroll = findViewById(R.id.scroll);
        contenido = findViewById(R.id.contenido);
        Ui.espaciar(contenido, 14);
        ajustarABarras(findViewById(R.id.raiz), null);
    }

    /** Layout "pantalla_sesion.xml": barra con logo y "salir", pestañas y columna desplazable. */
    protected void usarPantallaSesion(String rol, String[] pestanas) {
        setContentView(R.layout.pantalla_sesion);
        scroll = findViewById(R.id.scroll);
        contenido = findViewById(R.id.contenido);
        Ui.espaciar(contenido, 14);
        ((TextView) findViewById(R.id.txtLogo)).setText(Ui.logo(false));
        ((TextView) findViewById(R.id.txtRol)).setText(rol);
        findViewById(R.id.btnSalir).setOnClickListener(v -> Navegar.salir(this));

        nombresPestanas = pestanas;
        barraPestanas = findViewById(R.id.pestanas);
        Ui.espaciar(barraPestanas, 8);
        for (int i = 0; i < pestanas.length; i++) {
            final int indice = i;
            TextView t = Ui.texto(this, pestanas[i], 15, Colores.TEXTO, Ui.NEGRITA);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
            t.setOnClickListener(v -> cambiarPestana(indice));
            barraPestanas.addView(t, Ui.peso(1));
        }
        pintarPestanas();
        ajustarABarras(findViewById(R.id.raiz), findViewById(R.id.barraSuperior));
    }

    protected void cambiarPestana(int i) {
        pestana = i;
        pintarPestanas();
        refrescar();
        if (scroll != null) scroll.post(() -> scroll.scrollTo(0, 0));
    }

    private void pintarPestanas() {
        if (barraPestanas == null) return;
        for (int i = 0; i < nombresPestanas.length; i++) {
            TextView t = (TextView) barraPestanas.getChildAt(i);
            boolean sel = i == pestana;
            t.setTextColor(sel ? Colores.TARJETA : Colores.TEXTO);
            t.setBackground(Ui.conToque(Ui.redondo(sel ? Colores.ROJO : Colores.FONDO, Ui.dp(this, 12))));
        }
    }

    /**
     * Con Android 15 la app dibuja debajo de la barra de estado y de navegación.
     * Aquí se agrega ese espacio como relleno (y el del teclado cuando se abre).
     * @param barraSuperior vista que se pinta detrás de la barra de estado (o null)
     */
    protected void ajustarABarras(View raiz, View barraSuperior) {
        final int rellenoBarra = barraSuperior != null ? barraSuperior.getPaddingTop() : 0;
        ViewCompat.setOnApplyWindowInsetsListener(raiz, (v, insets) -> {
            Insets s = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(s.left, barraSuperior == null ? s.top : 0, s.right, s.bottom);
            if (barraSuperior != null) {
                barraSuperior.setPadding(barraSuperior.getPaddingLeft(), rellenoBarra + s.top,
                        barraSuperior.getPaddingRight(), barraSuperior.getPaddingBottom());
            }
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /* ==================== Dibujar el contenido ==================== */

    /** Borra la columna y la vuelve a llenar con construir(), sin perder la posición del scroll. */
    protected void refrescar() {
        if (contenido == null) return;
        final int y = scroll != null ? scroll.getScrollY() : 0;
        contenido.removeAllViews();
        sigId = 1;
        // Solo los formularios (que se dibujan una vez) llevan ids
        idsActivos = !reconstruirAlVolver() && !yaConstruida;
        construir(contenido);
        idsActivos = false;
        yaConstruida = true;
        if (scroll != null) scroll.post(() -> scroll.scrollTo(0, y));
    }

    /** Id para un campo creado desde Java (View.NO_ID si la pantalla se redibuja). */
    public int nuevoId() {
        return idsActivos ? 1000 + sigId++ : View.NO_ID;
    }

    /* ==================== Atajos ==================== */

    /** Intent explícito a otra pantalla. */
    protected void abrir(Class<?> pantalla) {
        startActivity(new Intent(this, pantalla));
    }

    protected void mostrarAviso(Aviso aviso) {
        Ui.aviso(this, aviso, "Regresar", null);
    }

    /**
     * Navegar.volverA() puede pedir que, al regresar a esta pantalla, se abra otra encima
     * (p. ej. "Ver mi proyecto" desde la pantalla de éxito).
     */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        abrirSiguiente(intent);
    }

    private void abrirSiguiente(Intent intent) {
        Intent siguiente = IntentCompat.getParcelableExtra(intent, Navegar.EXTRA_SIGUIENTE, Intent.class);
        if (siguiente != null) {
            intent.removeExtra(Navegar.EXTRA_SIGUIENTE);
            startActivity(siguiente);
        }
    }
}
