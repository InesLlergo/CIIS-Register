package mx.upaep.ciisregistry.ui.comun;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Mentoria;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.data.Sistema;
import mx.upaep.ciisregistry.ui.aliado.AliadoActivity;
import mx.upaep.ciisregistry.ui.alumno.AgendarAsesoriaActivity;
import mx.upaep.ciisregistry.ui.alumno.AlumnoActivity;
import mx.upaep.ciisregistry.ui.alumno.AlumnoProyectoActivity;
import mx.upaep.ciisregistry.ui.coord.CoordActivity;

/**
 * Pantalla de éxito a pantalla completa. Según el "tipo" cambia el texto y lo que hacen los botones:
 * evidencia enviada, asesoría agendada o cancelada, apoyo confirmado, registro exitoso y reporte listo.
 */
public class ExitoActivity extends Pantalla {

    public static final String EVIDENCIA = "evidencia";
    public static final String AGENDADA = "agendada";
    public static final String CANCELADA = "cancelada";
    public static final String APOYO = "apoyo";
    public static final String REGISTRO = "registro";   // dato = tipo de alta (estudiante, aliado…)
    public static final String REPORTE = "reporte";     // dato = nombre del archivo

    private static final String EXTRA_TIPO = "tipo";
    private static final String EXTRA_DATO = "dato";

    /** Abre la pantalla de éxito. */
    public static void abrir(Activity desde, String tipo, String dato) {
        Intent intent = new Intent(desde, ExitoActivity.class);
        intent.putExtra(EXTRA_TIPO, tipo);
        intent.putExtra(EXTRA_DATO, dato);
        desde.startActivity(intent);
    }

    @Override
    protected void crear(Bundle savedInstanceState) {
        setContentView(R.layout.activity_exito);
        ajustarABarras(findViewById(R.id.raiz), null);

        String tipo = getIntent().getStringExtra(EXTRA_TIPO);
        String dato = getIntent().getStringExtra(EXTRA_DATO);
        if (tipo == null) tipo = "";
        if (dato == null) dato = "";

        switch (tipo) {
            case EVIDENCIA:
                configurar(R.drawable.ic_check_circulo, "¡Evidencia enviada!", "Tu maestro(a) podrá verla en tu proyecto.",
                        "Ver mi proyecto",
                        () -> Navegar.volverA(this, AlumnoActivity.class, new Intent(this, AlumnoProyectoActivity.class)),
                        "Volver a mi página", () -> Navegar.volverA(this, AlumnoActivity.class));
                break;
            case AGENDADA:
                configurar(R.drawable.ic_evento_disponible, "¡Asesoría agendada!",
                        "Tu mentor recibirá la invitación. La verás en tu pestaña Mentorías.",
                        "Volver a mis mentorías", () -> Navegar.volverA(this, AlumnoActivity.class),
                        "Agregar a Calendar", this::agregarACalendario);
                break;
            case CANCELADA:
                configurar(R.drawable.ic_evento_cancelado, "Asesoría cancelada",
                        "Se avisó al mentor. Puedes agendar otra cuando quieras.",
                        "Volver a mis mentorías", () -> Navegar.volverA(this, AlumnoActivity.class),
                        "Agendar otra asesoría",
                        () -> Navegar.volverA(this, AlumnoActivity.class, new Intent(this, AgendarAsesoriaActivity.class)));
                break;
            case APOYO:
                configurar(R.drawable.ic_favorito, "¡Gracias por tu apoyo!",
                        "El proyecto se agregó a tu lista de proyectos que apoyas.",
                        "Volver a mi página", () -> Navegar.volverA(this, AliadoActivity.class),
                        null, null);
                break;
            case REGISTRO:
                final String alta = dato;
                boolean esMentoria = "mentoria".equals(alta);
                String mensaje = "estudiante".equals(alta) || "aliado".equals(alta)
                        ? "Ya puede activar su cuenta en Iniciar sesión → «¿Primera vez? Activa tu cuenta», con el correo registrado."
                        : "Los datos se guardaron correctamente.";
                configurar(R.drawable.ic_check_circulo, "¡Registro exitoso!", mensaje,
                        esMentoria ? "Agregar a Calendar" : "Registrar otro",
                        esMentoria ? this::agregarACalendario
                                : () -> Navegar.volverA(this, CoordActivity.class, new Intent(this, CoordActivity.claseAlta(alta))),
                        "Ir al inicio", () -> Navegar.volverA(this, CoordActivity.class));
                break;
            case REPORTE:
                configurar(R.drawable.ic_check_circulo, "Reporte listo",
                        dato + " se guardó en la carpeta Descargas de tu teléfono. Ábrelo con Excel o compártelo.",
                        "Compartir archivo", () -> {
                            // Intent implícito ACTION_SEND: correo, WhatsApp, Drive…
                            if (!Sistema.compartirReporte(this)) {
                                Toast.makeText(this, "Búscalo en la carpeta Descargas", Toast.LENGTH_LONG).show();
                            }
                        },
                        "Volver a reportes", this::finish);
                break;
            default:
                finish();
        }
    }

    private void configurar(int icono, String titulo, String mensaje, String primario, Runnable onPrimario,
                            String secundario, Runnable onSecundario) {
        ((ImageView) findViewById(R.id.imgIcono)).setImageResource(icono);
        ((TextView) findViewById(R.id.txtTitulo)).setText(titulo);
        ((TextView) findViewById(R.id.txtMensaje)).setText(mensaje);

        Button btnPrimario = findViewById(R.id.btnPrimario);
        btnPrimario.setText(primario);
        btnPrimario.setOnClickListener(v -> onPrimario.run());

        Button btnSecundario = findViewById(R.id.btnSecundario);
        if (secundario != null && onSecundario != null) {
            btnSecundario.setText(secundario);
            btnSecundario.setOnClickListener(v -> onSecundario.run());
        } else {
            btnSecundario.setVisibility(View.GONE);
        }
    }

    private void agregarACalendario() {
        Mentoria m = Repo.getUltimaMentoria();
        if (m == null || !Sistema.abrirEnCalendario(this, m)) {
            Toast.makeText(this, "No hay app de calendario", Toast.LENGTH_SHORT).show();
        }
    }
}
