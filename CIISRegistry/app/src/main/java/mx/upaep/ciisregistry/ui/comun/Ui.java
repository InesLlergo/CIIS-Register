package mx.upaep.ciisregistry.ui.comun;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.TypefaceSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Estatus;
import mx.upaep.ciisregistry.data.Fechas;
import mx.upaep.ciisregistry.data.Proyecto;

/**
 * Componentes reutilizables de la interfaz (lo que antes era Components.kt en Compose).
 * Cada método crea una vista de Android (TextView, LinearLayout…) ya con el estilo del Figma.
 * Las pantallas los van agregando a su columna de contenido con addView().
 */
public final class Ui {

    /* Pesos de letra */
    public static final int NORMAL = 0;
    public static final int MEDIA = 1;    // semibold
    public static final int NEGRITA = 2;  // bold
    public static final int GRUESA = 3;   // black

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private Ui() {
    }

    /* ==================== Utilidades ==================== */

    public static int dp(Context c, float valor) {
        return Math.round(valor * c.getResources().getDisplayMetrics().density);
    }

    /** Rectángulo de color con esquinas redondeadas. */
    public static GradientDrawable redondo(int color, float radioPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radioPx);
        return d;
    }

    public static GradientDrawable circulo(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        return d;
    }

    /** Agrega el efecto de "onda" al tocar. */
    public static Drawable conToque(Drawable fondo) {
        return new RippleDrawable(ColorStateList.valueOf(0x1F000000), fondo, null);
    }

    /** Separación vertical (u horizontal) entre los hijos de un LinearLayout, como Arrangement.spacedBy(). */
    public static void espaciar(LinearLayout l, int espacioDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.TRANSPARENT);
        int e = dp(l.getContext(), espacioDp);
        d.setSize(e, e);
        l.setDividerDrawable(d);
        l.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
    }

    public static LinearLayout columna(Context c, int espacioDp) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        if (espacioDp > 0) espaciar(l, espacioDp);
        return l;
    }

    public static LinearLayout fila(Context c, int espacioDp) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        if (espacioDp > 0) espaciar(l, espacioDp);
        return l;
    }

    /** Parámetros con peso (para repartir el ancho en una fila). */
    public static LinearLayout.LayoutParams peso(float peso) {
        return new LinearLayout.LayoutParams(0, WRAP, peso);
    }

    public static LinearLayout.LayoutParams ajustado() {
        return new LinearLayout.LayoutParams(WRAP, WRAP);
    }

    /* ==================== Textos ==================== */

    public static TextView texto(Context c, CharSequence s, float sp, int color, int peso) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        aplicarPeso(t, peso);
        return t;
    }

    public static void aplicarPeso(TextView t, int peso) {
        switch (peso) {
            case MEDIA:
                t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                break;
            case NEGRITA:
                t.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
                break;
            case GRUESA:
                t.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
                break;
            default:
                t.setTypeface(Typeface.SANS_SERIF);
        }
    }

    /** headlineMedium: títulos de pantalla. */
    public static TextView titular(Context c, String s) {
        return texto(c, s, 24, Colores.TEXTO, NEGRITA);
    }

    /** titleMedium: título de cada tarjeta o sección. */
    public static TextView tituloSeccion(Context c, String s) {
        return texto(c, s, 18, Colores.TEXTO, NEGRITA);
    }

    /** Texto gris normal. */
    public static TextView textoSuave(Context c, String s) {
        return texto(c, s, 14, Colores.SUAVE, NORMAL);
    }

    /** bodySmall gris: notas y ayudas. */
    public static TextView nota(Context c, String s) {
        return texto(c, s, 12, Colores.SUAVE, NORMAL);
    }

    /** Logo "CIIS REGISTRY": CIIS rojo y grueso, REGISTRY normal. */
    public static CharSequence logo(boolean claro) {
        SpannableStringBuilder s = new SpannableStringBuilder();
        s.append("CIIS ");
        s.setSpan(new TypefaceSpan("sans-serif-black"), 0, 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        s.setSpan(new ForegroundColorSpan(claro ? Color.WHITE : Colores.ROJO), 0, 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int inicio = s.length();
        s.append("REGISTRY");
        s.setSpan(new TypefaceSpan("sans-serif-medium"), inicio, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        s.setSpan(new ForegroundColorSpan(claro ? Color.WHITE : Colores.TEXTO), inicio, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return s;
    }

    public static TextView vistaLogo(Context c, float sp) {
        TextView t = texto(c, logo(false), sp, Colores.TEXTO, NORMAL);
        t.setLetterSpacing(0.05f);
        return t;
    }

    /* ==================== Íconos ==================== */

    public static ImageView icono(Context c, int recurso, int color, int tamDp) {
        ImageView i = new ImageView(c);
        i.setImageResource(recurso);
        i.setImageTintList(ColorStateList.valueOf(color));
        i.setLayoutParams(new LinearLayout.LayoutParams(dp(c, tamDp), dp(c, tamDp)));
        return i;
    }

    /** Ícono dentro de un círculo de color claro (como en ItemLista y los avisos). */
    public static FrameLayout iconoEnCirculo(Context c, int recurso, int color, int fondo, int tamDp, int tamIconoDp) {
        FrameLayout caja = new FrameLayout(c);
        caja.setBackground(circulo(fondo));
        ImageView i = icono(c, recurso, color, tamIconoDp);
        caja.addView(i, new FrameLayout.LayoutParams(dp(c, tamIconoDp), dp(c, tamIconoDp), Gravity.CENTER));
        caja.setLayoutParams(new LinearLayout.LayoutParams(dp(c, tamDp), dp(c, tamDp)));
        return caja;
    }

    /* ==================== Contenedores ==================== */

    /** Tarjeta blanca con sombra y esquinas redondeadas. Sus hijos van separados 8 dp. */
    public static LinearLayout tarjeta(Context c) {
        return tarjeta(c, 16, null);
    }

    public static LinearLayout tarjeta(Context c, int paddingDp, Runnable onClick) {
        LinearLayout t = columna(c, 8);
        Drawable fondo = redondo(Colores.TARJETA, dp(c, 16));
        t.setBackground(onClick != null ? conToque(fondo) : fondo);
        t.setElevation(dp(c, 3));
        int p = dp(c, paddingDp);
        t.setPadding(p, p, p, p);
        if (onClick != null) t.setOnClickListener(v -> onClick.run());
        return t;
    }

    /** Encabezado de pantalla: "← Volver" (opcional), título y subtítulo. */
    public static LinearLayout encabezado(Context c, String titulo, String subtitulo, String volver, Runnable onVolver) {
        LinearLayout col = columna(c, 4);
        if (volver != null && onVolver != null) {
            LinearLayout fila = fila(c, 4);
            fila.setBackground(conToque(redondo(Color.TRANSPARENT, dp(c, 8))));
            fila.setPadding(dp(c, 2), dp(c, 4), dp(c, 6), dp(c, 4));
            fila.addView(icono(c, R.drawable.ic_volver, Colores.ROJO, 18));
            fila.addView(texto(c, volver, 16, Colores.ROJO, MEDIA));
            fila.setOnClickListener(v -> onVolver.run());
            col.addView(fila, ajustado());
        }
        col.addView(titular(c, titulo));
        if (subtitulo != null) col.addView(textoSuave(c, subtitulo));
        return col;
    }

    /* ==================== Botones ==================== */

    /** Botón/Primario: rojo con letras blancas. icono = 0 si no lleva. */
    public static LinearLayout botonPrimario(Context c, String texto, int icono, Runnable onClick) {
        return boton(c, texto, icono, true, onClick);
    }

    /** Botón/Secundario: blanco con borde rojo. */
    public static LinearLayout botonSecundario(Context c, String texto, int icono, Runnable onClick) {
        return boton(c, texto, icono, false, onClick);
    }

    private static LinearLayout boton(Context c, String texto, int icono, boolean primario, Runnable onClick) {
        LinearLayout b = new LinearLayout(c);
        b.setOrientation(LinearLayout.HORIZONTAL);
        b.setGravity(Gravity.CENTER);
        b.setMinimumHeight(dp(c, primario ? 48 : 50));
        b.setBackgroundResource(primario ? R.drawable.bg_boton : R.drawable.bg_boton_sec);
        b.setPadding(dp(c, 16), dp(c, 8), dp(c, 16), dp(c, 8));
        b.setClickable(true);
        b.setFocusable(true);
        int color = primario ? Color.WHITE : Colores.ROJO;
        if (icono != 0) {
            ImageView i = icono(c, icono, color, 20);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(c, 20), dp(c, 20));
            lp.setMarginEnd(dp(c, 8));
            b.addView(i, lp);
        }
        TextView t = texto(c, texto, 16, color, NEGRITA);
        t.setGravity(Gravity.CENTER);
        b.addView(t);
        b.setOnClickListener(v -> onClick.run());
        return b;
    }

    /* ==================== Campos ==================== */

    private static TextView etiqueta(Context c, String s) {
        return texto(c, s, 13, Colores.TEXTO, MEDIA);
    }

    /** Campo/Texto: etiqueta, caja de texto y ayuda opcional. */
    public static final class CampoTexto {
        public final LinearLayout vista;
        public final EditText edit;

        CampoTexto(LinearLayout vista, EditText edit) {
            this.vista = vista;
            this.edit = edit;
        }

        public String valor() {
            return edit.getText().toString();
        }

        /** Borde rojo cuando hay error. */
        public void setError(boolean error) {
            int l = edit.getPaddingLeft(), t = edit.getPaddingTop(), r = edit.getPaddingRight(), b = edit.getPaddingBottom();
            edit.setBackgroundResource(error ? R.drawable.bg_campo_error : R.drawable.bg_campo_texto);
            edit.setPadding(l, t, r, b);
        }

        /** Campo que solo se lee (se llena solo). */
        public void soloLectura() {
            edit.setKeyListener(null);
            edit.setFocusable(false);
        }
    }

    /**
     * @param tipo   InputType, por ejemplo InputType.TYPE_CLASS_TEXT
     * @param lineas 1 = una sola línea; más = texto largo
     */
    public static CampoTexto campoTexto(Pantalla p, String etiqueta, String valor, String ayuda, int tipo, int lineas) {
        LinearLayout col = columna(p, 0);
        col.addView(etiqueta(p, etiqueta));
        EditText e = new AppCompatEditText(p);
        e.setId(p.nuevoId());
        e.setBackgroundResource(R.drawable.bg_campo_texto);
        e.setPadding(dp(p, 14), dp(p, 12), dp(p, 14), dp(p, 12));
        e.setMinHeight(dp(p, 54));
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        e.setTextColor(Colores.TEXTO);
        e.setHintTextColor(Colores.SUAVE);
        if (lineas > 1) {
            e.setInputType(tipo | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            e.setMinLines(lineas);
            e.setGravity(Gravity.TOP | Gravity.START);
        } else {
            e.setInputType(tipo);
            e.setMaxLines(1);
        }
        e.setText(valor);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.topMargin = dp(p, 6);
        col.addView(e, lp);
        if (ayuda != null) {
            TextView a = nota(p, ayuda);
            a.setPadding(0, dp(p, 4), 0, 0);
            col.addView(a);
        }
        return new CampoTexto(col, e);
    }

    /** Campo/Lista: etiqueta y una lista desplegable (Spinner). */
    public static final class CampoLista {
        public final LinearLayout vista;
        public final Spinner spinner;
        private final boolean conMarcador;
        private String actual;

        CampoLista(LinearLayout vista, Spinner spinner, boolean conMarcador, String actual) {
            this.vista = vista;
            this.spinner = spinner;
            this.conMarcador = conMarcador;
            this.actual = actual;
        }

        /** Opción elegida, o "" si todavía no eligen. */
        public String valor() {
            return actual;
        }

        /** Regresa al marcador "Elige…". */
        public void limpiar() {
            if (!conMarcador) return;
            actual = "";
            spinner.setSelection(0);
        }
    }

    /**
     * @param seleccion opción elegida al inicio ("" = ninguna; se muestra el marcador)
     * @param onSelect  se llama cuando cambia la opción (puede ser null)
     */
    public static CampoLista campoLista(Pantalla p, String etiqueta, List<String> opciones, String seleccion,
                                        String marcador, Consumer<String> onSelect) {
        LinearLayout col = columna(p, 0);
        col.addView(etiqueta(p, etiqueta));

        final boolean conMarcador = seleccion.isEmpty() || !opciones.contains(seleccion);
        final List<String> elementos = new ArrayList<>();
        if (conMarcador) elementos.add(marcador);
        elementos.addAll(opciones);

        ArrayAdapter<String> adaptador = new ArrayAdapter<String>(p, R.layout.item_lista_campo, elementos) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView v = (TextView) super.getView(position, convertView, parent);
                v.setTextColor(conMarcador && position == 0 ? Colores.SUAVE : Colores.TEXTO);
                return v;
            }
        };
        adaptador.setDropDownViewResource(R.layout.item_lista_opcion);

        Spinner s = new AppCompatSpinner(p);
        s.setId(p.nuevoId());
        s.setBackgroundResource(R.drawable.bg_spinner);
        s.setAdapter(adaptador);
        s.setSelection(conMarcador ? 0 : elementos.indexOf(seleccion), false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, dp(p, 54));
        lp.topMargin = dp(p, 6);
        col.addView(s, lp);

        final CampoLista campo = new CampoLista(col, s, conMarcador, conMarcador ? "" : seleccion);
        s.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String v = conMarcador && position == 0 ? "" : elementos.get(position);
                if (!v.equals(campo.actual)) {
                    campo.actual = v;
                    if (onSelect != null) onSelect.accept(v);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        return campo;
    }

    /** Campo de fecha: al tocarlo se abre el calendario (DatePickerDialog). */
    public static final class CampoFecha {
        public final LinearLayout vista;
        private final TextView caja;
        private LocalDate fecha;

        CampoFecha(LinearLayout vista, TextView caja) {
            this.vista = vista;
            this.caja = caja;
        }

        public LocalDate getFecha() {
            return fecha;
        }

        public void setFecha(LocalDate f) {
            fecha = f;
            caja.setText(f != null ? Fechas.larga(f) : "Elige una fecha");
            caja.setTextColor(f != null ? Colores.TEXTO : Colores.SUAVE);
        }
    }

    public static CampoFecha campoFecha(Context c, String etiqueta, LocalDate inicial) {
        LinearLayout col = columna(c, 0);
        col.addView(etiqueta(c, etiqueta));
        TextView caja = texto(c, "", 16, Colores.TEXTO, NORMAL);
        caja.setGravity(Gravity.CENTER_VERTICAL);
        caja.setMinHeight(dp(c, 56));
        caja.setPadding(dp(c, 16), 0, dp(c, 16), 0);
        caja.setBackground(conToque(fondoCampo(c)));
        Drawable cal = ContextCompat.getDrawable(c, R.drawable.ic_evento);
        caja.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, cal, null);
        caja.setCompoundDrawableTintList(ColorStateList.valueOf(Colores.SUAVE));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.topMargin = dp(c, 6);
        col.addView(caja, lp);

        final CampoFecha campo = new CampoFecha(col, caja);
        campo.setFecha(inicial);
        caja.setOnClickListener(v -> {
            LocalDate f = campo.getFecha() != null ? campo.getFecha() : LocalDate.now();
            // El mes del DatePicker va de 0 a 11
            new DatePickerDialog(c, (picker, anio, mes, dia) -> campo.setFecha(LocalDate.of(anio, mes + 1, dia)),
                    f.getYear(), f.getMonthValue() - 1, f.getDayOfMonth()).show();
        });
        return campo;
    }

    private static GradientDrawable fondoCampo(Context c) {
        GradientDrawable d = redondo(Colores.TARJETA, dp(c, 12));
        d.setStroke(dp(c, 1), Colores.BORDE);
        return d;
    }

    /* ==================== Tarjetas y filas ==================== */

    public static View chipEstatus(Context c, Estatus e) {
        switch (e) {
            case EN_PROGRESO:
                return chip(c, e.getTexto(), Colores.ROJO_SUAVE, Colores.ROJO);
            case TERMINADO:
                return chip(c, e.getTexto(), Colores.VERDE_SUAVE, Colores.VERDE);
            case ARCHIVADO:
                return chip(c, e.getTexto(), Colores.MORADO_SUAVE, Colores.MORADO);
            default:
                return chip(c, e.getTexto(), Colores.GRIS_CHIP, Colores.SUAVE);
        }
    }

    public static View chip(Context c, String texto, int fondo, int color) {
        LinearLayout l = fila(c, 6);
        l.setBackground(redondo(fondo, dp(c, 50)));
        l.setPadding(dp(c, 10), dp(c, 4), dp(c, 10), dp(c, 4));
        View punto = new View(c);
        punto.setBackground(circulo(color));
        l.addView(punto, new LinearLayout.LayoutParams(dp(c, 7), dp(c, 7)));
        l.addView(texto(c, texto, 12, color, NEGRITA));
        l.setLayoutParams(ajustado());
        return l;
    }

    /** Barra de avance (0 a 100 %). */
    public static View barraAvance(Context c, int pct, int color) {
        pct = Math.max(0, Math.min(100, pct));
        LinearLayout fondo = new LinearLayout(c);
        fondo.setOrientation(LinearLayout.HORIZONTAL);
        fondo.setBackground(redondo(Colores.BARRA_FONDO, dp(c, 6)));
        fondo.setClipToOutline(true);
        View lleno = new View(c);
        lleno.setBackground(redondo(color, dp(c, 6)));
        fondo.addView(lleno, new LinearLayout.LayoutParams(0, MATCH, pct));
        fondo.addView(new View(c), new LinearLayout.LayoutParams(0, MATCH, 100 - pct));
        fondo.setLayoutParams(new LinearLayout.LayoutParams(MATCH, dp(c, 10)));
        return fondo;
    }

    /** Foto (o inicial) del proyecto en un cuadro redondeado. */
    private static FrameLayout miniatura(Context c, Proyecto p, int tamDp) {
        FrameLayout caja = new FrameLayout(c);
        caja.setBackground(redondo(p.getColor(), dp(c, 12)));
        caja.setClipToOutline(true);
        Bitmap foto = p.getFotoProyecto();
        if (foto != null) {
            caja.addView(imagen(c, foto), new FrameLayout.LayoutParams(MATCH, MATCH));
        } else {
            TextView t = texto(c, p.getNombre().substring(0, 1), 20, Color.WHITE, GRUESA);
            caja.addView(t, new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER));
        }
        caja.setLayoutParams(new LinearLayout.LayoutParams(dp(c, tamDp), dp(c, tamDp)));
        return caja;
    }

    public static ImageView imagen(Context c, Bitmap foto) {
        ImageView i = new ImageView(c);
        i.setScaleType(ImageView.ScaleType.CENTER_CROP);
        i.setImageBitmap(foto);
        return i;
    }

    /** Tarjeta/Proyecto: nombre, ODS, estatus y avance. "pie" es una vista extra al final (puede ser null). */
    public static LinearLayout tarjetaProyecto(Context c, Proyecto p, Runnable onClick, View pie) {
        LinearLayout t = tarjeta(c, 16, onClick);

        LinearLayout arriba = fila(c, 12);
        arriba.addView(miniatura(c, p, 44));
        LinearLayout col = columna(c, 0);
        col.addView(texto(c, p.getNombre(), 16, Colores.TEXTO, MEDIA));
        col.addView(nota(c, p.getOds()));
        arriba.addView(col, peso(1));
        if (onClick != null) arriba.addView(icono(c, R.drawable.ic_flecha_derecha, Colores.SUAVE, 24));
        t.addView(arriba);

        LinearLayout medio = fila(c, 8);
        medio.addView(chipEstatus(c, p.getEstatus()));
        TextView avance = nota(c, p.getAvance() + "% · " + p.getPeriodo());
        avance.setGravity(Gravity.END);
        medio.addView(avance, peso(1));
        t.addView(medio);

        t.addView(barraAvance(c, p.getAvance(), Colores.ROJO));
        if (pie != null) t.addView(pie);
        return t;
    }

    /** Tarjeta/Dato: número grande con su etiqueta. */
    public static LinearLayout tarjetaDato(Context c, String valor, String etiqueta, int color) {
        LinearLayout t = columna(c, 0);
        t.setBackground(redondo(Colores.TARJETA, dp(c, 16)));
        t.setElevation(dp(c, 3));
        int p = dp(c, 14);
        t.setPadding(p, p, p, p);
        t.addView(texto(c, valor, 26, color, GRUESA));
        t.addView(nota(c, etiqueta));
        return t;
    }

    /** Dos vistas lado a lado con el mismo ancho (y el mismo alto). */
    public static LinearLayout filaDeDos(Context c, View a, View b) {
        LinearLayout f = fila(c, 12);
        f.setGravity(Gravity.NO_GRAVITY);
        f.addView(a, new LinearLayout.LayoutParams(0, MATCH, 1));
        f.addView(b, new LinearLayout.LayoutParams(0, MATCH, 1));
        return f;
    }

    /**
     * Item/Lista: ícono en círculo, título, subtítulo y flecha (si se puede tocar).
     * icono = 0 si no lleva; derecha = vista en lugar de la flecha (puede ser null).
     */
    public static LinearLayout itemLista(Context c, String titulo, String subtitulo, int icono, int colorIcono,
                                         View derecha, Runnable onClick) {
        LinearLayout f = fila(c, 12);
        Drawable fondo = redondo(Colores.FONDO, dp(c, 12));
        f.setBackground(onClick != null ? conToque(fondo) : fondo);
        f.setPadding(dp(c, 12), dp(c, 10), dp(c, 12), dp(c, 10));
        if (icono != 0) {
            f.addView(iconoEnCirculo(c, icono, colorIcono, ColorUtils.setAlphaComponent(colorIcono, 31), 40, 22));
        }
        LinearLayout col = columna(c, 0);
        col.addView(texto(c, titulo, 16, Colores.TEXTO, MEDIA));
        if (subtitulo != null) col.addView(nota(c, subtitulo));
        f.addView(col, peso(1));
        if (derecha != null) {
            f.addView(derecha);
        } else if (onClick != null) {
            f.addView(icono(c, R.drawable.ic_flecha_derecha, Colores.SUAVE, 24));
        }
        if (onClick != null) f.setOnClickListener(v -> onClick.run());
        return f;
    }

    /** Fila/Dato: etiqueta a la izquierda y valor a la derecha. */
    public static LinearLayout filaDato(Context c, String etiqueta, String valor) {
        LinearLayout f = fila(c, 12);
        f.setGravity(Gravity.TOP);
        f.setPadding(0, dp(c, 2), 0, dp(c, 2));
        f.addView(texto(c, etiqueta, 14, Colores.SUAVE, NORMAL), peso(1));
        TextView v = texto(c, valor, 14, Colores.TEXTO, MEDIA);
        v.setGravity(Gravity.END);
        f.addView(v, peso(1.3f));
        return f;
    }

    /** Foto de perfil redonda, o las iniciales si no hay foto. */
    public static FrameLayout fotoRedonda(Context c, Bitmap foto, String iniciales, int tamDp) {
        FrameLayout caja = new FrameLayout(c);
        caja.setBackground(circulo(Colores.ROJO_SUAVE));
        caja.setClipToOutline(true);
        if (foto != null) {
            caja.addView(imagen(c, foto), new FrameLayout.LayoutParams(MATCH, MATCH));
        } else {
            TextView t = texto(c, iniciales, tamDp / 2.8f, Colores.ROJO, GRUESA);
            caja.addView(t, new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER));
        }
        caja.setLayoutParams(new LinearLayout.LayoutParams(dp(c, tamDp), dp(c, tamDp)));
        return caja;
    }

    /** "Ana López Pérez" -> "AL" */
    public static String iniciales(String nombre) {
        StringBuilder s = new StringBuilder();
        for (String parte : nombre.trim().split("\\s+")) {
            if (!parte.isEmpty() && s.length() < 2) s.append(parte.charAt(0));
        }
        return s.toString();
    }

    /* ==================== Avisos (ventanas de error y éxito del Figma) ==================== */

    public static void aviso(Activity a, Aviso aviso, String boton, Runnable alCerrar) {
        Dialog d = new Dialog(a);
        int color = aviso.exito ? Colores.VERDE : Colores.ROJO;
        LinearLayout col = columnaDialogo(a);
        col.addView(iconoEnCirculo(a, aviso.exito ? R.drawable.ic_check_circulo : R.drawable.ic_error,
                color, ColorUtils.setAlphaComponent(color, 31), 64, 36));
        col.addView(textoCentrado(a, aviso.titulo, 22, Colores.TEXTO, NEGRITA));
        col.addView(textoCentrado(a, aviso.mensaje, 14, Colores.SUAVE, NORMAL));
        col.addView(botonPrimario(a, boton, 0, d::dismiss), new LinearLayout.LayoutParams(MATCH, WRAP));
        d.setOnDismissListener(x -> {
            if (alCerrar != null) alCerrar.run();
        });
        mostrar(a, d, col);
    }

    /** Ventana de confirmación (p. ej. cancelar asesoría). */
    public static void confirmar(Activity a, String titulo, String mensaje, String si, String no, Runnable onSi) {
        Dialog d = new Dialog(a);
        LinearLayout col = columnaDialogo(a);
        col.addView(iconoEnCirculo(a, R.drawable.ic_error, Colores.AMBAR, Colores.AMBAR_SUAVE, 64, 36));
        col.addView(textoCentrado(a, titulo, 22, Colores.TEXTO, NEGRITA));
        col.addView(textoCentrado(a, mensaje, 14, Colores.SUAVE, NORMAL));
        col.addView(botonPrimario(a, si, 0, () -> {
            d.dismiss();
            onSi.run();
        }), new LinearLayout.LayoutParams(MATCH, WRAP));
        col.addView(botonSecundario(a, no, 0, d::dismiss), new LinearLayout.LayoutParams(MATCH, WRAP));
        mostrar(a, d, col);
    }

    private static LinearLayout columnaDialogo(Context c) {
        LinearLayout col = columna(c, 12);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setBackground(redondo(Colores.TARJETA, dp(c, 20)));
        int p = dp(c, 24);
        col.setPadding(p, p, p, p);
        return col;
    }

    private static TextView textoCentrado(Context c, String s, float sp, int color, int peso) {
        TextView t = texto(c, s, sp, color, peso);
        t.setGravity(Gravity.CENTER);
        t.setLayoutParams(new LinearLayout.LayoutParams(MATCH, WRAP));
        return t;
    }

    private static void mostrar(Activity a, Dialog d, View contenido) {
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setContentView(contenido);
        d.show();
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int ancho = Math.min(dp(a, 360), a.getResources().getDisplayMetrics().widthPixels - dp(a, 48));
            w.setLayout(ancho, WRAP);
        }
    }

    /** Recorta un texto largo con "…". */
    public static void unaLinea(TextView t) {
        t.setMaxLines(1);
        t.setEllipsize(TextUtils.TruncateAt.END);
    }
}
