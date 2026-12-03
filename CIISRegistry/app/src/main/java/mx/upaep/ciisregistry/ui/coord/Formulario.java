package mx.upaep.ciisregistry.ui.coord;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.LinearLayout;

import mx.upaep.ciisregistry.ui.comun.Aviso;
import mx.upaep.ciisregistry.ui.comun.ExitoActivity;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** Pantalla base de los formularios de alta: encabezado "← Registro", campos y avisos. */
public abstract class Formulario extends Pantalla {

    protected static final Aviso FALTAN = new Aviso("Faltan datos obligatorios", "Completa todos los campos antes de registrar.");

    protected abstract String titulo();

    protected abstract String subtitulo();

    /** "estudiante", "aliado", "mentor", "proyecto" o "mentoria" (para la pantalla de éxito). */
    protected abstract String tipo();

    /** Agrega los campos del formulario. */
    protected abstract void campos(LinearLayout c);

    @Override
    protected void crear(Bundle savedInstanceState) {
        usarPantallaDesplazable();
        refrescar(); // se dibuja una sola vez
    }

    @Override
    protected final void construir(LinearLayout c) {
        c.addView(Ui.encabezado(this, titulo(), subtitulo(), "Registro", this::finish));
        campos(c);
    }

    /** Registro guardado: abre "¡Registro exitoso!" y cierra el formulario. */
    protected void exito() {
        ExitoActivity.abrir(this, ExitoActivity.REGISTRO, tipo());
        finish();
    }

    protected static boolean correoValido(String correo) {
        return Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches();
    }

    protected static boolean vacio(String s) {
        return s.trim().isEmpty();
    }
}
