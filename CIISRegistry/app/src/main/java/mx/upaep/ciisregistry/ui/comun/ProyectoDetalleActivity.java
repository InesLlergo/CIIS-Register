package mx.upaep.ciisregistry.ui.comun;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Proyecto;
import mx.upaep.ciisregistry.data.Repo;

/**
 * DetalleProyecto/claro (coordinador) y DetalleProyectoAliado/claro.
 * El coordinador además puede archivar o reactivar el proyecto.
 */
public class ProyectoDetalleActivity extends Pantalla {

    private static final String EXTRA_ID = "id";
    private static final String EXTRA_COORD = "coord";

    /** Intent explícito con el id del proyecto como extra. */
    public static void abrir(Activity desde, int proyectoId, boolean comoCoordinador) {
        Intent intent = new Intent(desde, ProyectoDetalleActivity.class);
        intent.putExtra(EXTRA_ID, proyectoId);
        intent.putExtra(EXTRA_COORD, comoCoordinador);
        desde.startActivity(intent);
    }

    @Override
    protected void crear(Bundle savedInstanceState) {
        usarPantallaDesplazable();
    }

    @Override
    protected boolean reconstruirAlVolver() {
        return true;
    }

    @Override
    protected void construir(LinearLayout c) {
        Proyecto p = Repo.proyecto(getIntent().getIntExtra(EXTRA_ID, 0));
        if (p == null) {
            finish();
            return;
        }
        SeccionesProyecto.detalle(this, c, p, "Volver", this::finish);
        if (getIntent().getBooleanExtra(EXTRA_COORD, false)) {
            if (p.isArchivado()) {
                c.addView(Ui.botonSecundario(this, "Reactivar proyecto", R.drawable.ic_desarchivar, () -> {
                    p.setArchivado(false);
                    refrescar();
                }));
            } else {
                c.addView(Ui.botonSecundario(this, "Archivar proyecto", R.drawable.ic_archivar, () -> {
                    p.setArchivado(true);
                    refrescar();
                }));
            }
        }
    }
}
