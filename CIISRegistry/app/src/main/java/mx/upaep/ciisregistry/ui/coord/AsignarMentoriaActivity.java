package mx.upaep.ciisregistry.ui.coord;

import android.os.Bundle;
import android.widget.LinearLayout;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import mx.upaep.ciisregistry.data.Estudiante;
import mx.upaep.ciisregistry.data.Fechas;
import mx.upaep.ciisregistry.data.Mentor;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.ui.comun.Aviso;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** AsignarMentoria/claro. */
public class AsignarMentoriaActivity extends Formulario {

    private static final String CLAVE_FECHA = "fecha";
    private LocalDate fechaGuardada;
    private Ui.CampoFecha fecha;

    @Override
    protected String titulo() {
        return "Asignar mentoría";
    }

    @Override
    protected String subtitulo() {
        return "Elige qué mentor se hará cargo del estudiante.";
    }

    @Override
    protected String tipo() {
        return "mentoria";
    }

    @Override
    protected void crear(Bundle savedInstanceState) {
        if (savedInstanceState != null && savedInstanceState.getString(CLAVE_FECHA) != null) {
            fechaGuardada = LocalDate.parse(savedInstanceState.getString(CLAVE_FECHA));
        }
        super.crear(savedInstanceState);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (fecha != null && fecha.getFecha() != null) outState.putString(CLAVE_FECHA, fecha.getFecha().toString());
    }

    @Override
    protected void campos(LinearLayout c) {
        Map<String, Estudiante> etiquetas = new LinkedHashMap<>();
        for (Estudiante e : Repo.estudiantes) {
            if (e.isActivo()) etiquetas.put(e.getMatricula() + " — " + e.getNombre(), e);
        }
        Map<String, Mentor> mentores = new LinkedHashMap<>();
        for (Mentor m : Repo.mentores) mentores.put(m.getNombre() + " · " + m.getTema(), m);

        Ui.CampoLista estudiante = Ui.campoLista(this, "Estudiante *", new ArrayList<>(etiquetas.keySet()), "", "Elige…", null);
        c.addView(estudiante.vista);
        Ui.CampoLista mentor = Ui.campoLista(this, "Mentor *", new ArrayList<>(mentores.keySet()), "", "Elige…", null);
        c.addView(mentor.vista);
        Ui.CampoLista hora = Ui.campoLista(this, "Hora *", Repo.horas, "", "Elige…", null);
        c.addView(hora.vista);
        fecha = Ui.campoFecha(this, "Fecha *", fechaGuardada);
        c.addView(fecha.vista);
        c.addView(Ui.nota(this, "Al guardar podrás agregarla a Calendar con el correo del mentor."));

        c.addView(Ui.botonPrimario(this, "Asignar mentoría", 0, () -> {
            Estudiante e = etiquetas.get(estudiante.valor());
            Mentor m = mentores.get(mentor.valor());
            LocalDate f = fecha.getFecha();
            String h = hora.valor();
            if (e == null || m == null || f == null || h.isEmpty()) {
                mostrarAviso(FALTAN);
            } else if (e.getProyectoId() == null) {
                mostrarAviso(new Aviso("Estudiante sin proyecto", "Solo se pueden asignar mentorías a estudiantes con un proyecto."));
            } else if (f.isBefore(Repo.hoy())) {
                mostrarAviso(new Aviso("Fecha no válida", "La fecha de la mentoría no puede ser anterior a hoy."));
            } else if (Repo.mentorOcupado(m.getNombre(), f, h)) {
                mostrarAviso(new Aviso("Mentor no disponible",
                        m.getNombre() + " ya tiene una mentoría el " + Fechas.larga(f) + " a las " + h + "."));
            } else {
                Repo.agendar(f, h, e.getMatricula(), m);
                exito();
            }
        }));
    }
}
