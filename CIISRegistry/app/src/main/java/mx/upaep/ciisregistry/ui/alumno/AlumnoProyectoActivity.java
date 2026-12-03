package mx.upaep.ciisregistry.ui.alumno;

import android.os.Bundle;
import android.widget.LinearLayout;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Estatus;
import mx.upaep.ciisregistry.data.Estudiante;
import mx.upaep.ciisregistry.data.Proyecto;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.ui.comun.Colores;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.SeccionesProyecto;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** Mi proyecto (Proyectos y evidencias). */
public class AlumnoProyectoActivity extends Pantalla {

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
        Estudiante e = Repo.getAlumno();
        Proyecto p = Repo.proyecto(e.getProyectoId());
        if (p == null) {
            finish();
            return;
        }
        c.addView(Ui.encabezado(this, "Mi proyecto", null, "Volver", this::finish));

        LinearLayout t = Ui.tarjeta(this);
        t.addView(Ui.texto(this, p.getNombre(), 22, Colores.TEXTO, Ui.NEGRITA));
        t.addView(Ui.textoSuave(this, p.getOds()));
        LinearLayout fila = Ui.fila(this, 8);
        fila.addView(Ui.chipEstatus(this, p.getEstatus()));
        fila.addView(Ui.texto(this, e.getRol(), 16, Colores.TEXTO, Ui.MEDIA));
        t.addView(fila);
        t.addView(Ui.textoSuave(this, Repo.integrantesActivos(p) + " integrantes activos"));
        c.addView(t);

        c.addView(SeccionesProyecto.tarjetaAvance(this, p));

        LinearLayout obj = Ui.tarjeta(this);
        obj.addView(Ui.tituloSeccion(this, "Objetivos"));
        for (int i = 0; i < p.getObjetivos().size(); i++) {
            obj.addView(SeccionesProyecto.filaObjetivo(this, p.getObjetivos().get(i), i + 1, false));
        }
        c.addView(obj);

        LinearLayout ev = Ui.tarjeta(this);
        ev.addView(Ui.tituloSeccion(this, "Evidencias del equipo"));
        if (p.getEvidencias().isEmpty()) ev.addView(Ui.textoSuave(this, "Todavía no hay evidencias. ¡Sube la primera!"));
        else SeccionesProyecto.galeriaEvidencias(this, ev, p.getEvidencias());
        LinearLayout subir = Ui.botonPrimario(this, "Subir evidencia", R.drawable.ic_camara, () -> abrir(SubirEvidenciaActivity.class));
        subir.setEnabled(p.getEstatus() != Estatus.ARCHIVADO);
        ev.addView(subir);
        c.addView(ev);
    }
}
