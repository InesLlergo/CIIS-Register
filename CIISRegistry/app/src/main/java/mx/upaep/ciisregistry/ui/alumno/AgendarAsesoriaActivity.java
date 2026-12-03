package mx.upaep.ciisregistry.ui.alumno;

import android.os.Bundle;
import android.text.InputType;
import android.widget.LinearLayout;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import mx.upaep.ciisregistry.data.Estudiante;
import mx.upaep.ciisregistry.data.Fechas;
import mx.upaep.ciisregistry.data.Mentor;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.ui.comun.Aviso;
import mx.upaep.ciisregistry.ui.comun.ExitoActivity;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** AgendarAsesoria/claro. */
public class AgendarAsesoriaActivity extends Pantalla {

    private static final String CLAVE_FECHA = "fecha";
    private LocalDate fechaGuardada;
    private Ui.CampoFecha fecha;

    @Override
    protected void crear(Bundle savedInstanceState) {
        if (savedInstanceState != null && savedInstanceState.getString(CLAVE_FECHA) != null) {
            fechaGuardada = LocalDate.parse(savedInstanceState.getString(CLAVE_FECHA));
        }
        usarPantallaDesplazable();
        refrescar();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (fecha != null && fecha.getFecha() != null) outState.putString(CLAVE_FECHA, fecha.getFecha().toString());
    }

    @Override
    protected void construir(LinearLayout c) {
        Estudiante e = Repo.getAlumno();
        c.addView(Ui.encabezado(this, "Agendar asesoría", "Elige con qué mentor quieres tu asesoría.", "Mentorías", this::finish));

        List<String> nombres = new ArrayList<>();
        for (Mentor m : Repo.mentores) nombres.add(m.getNombre());

        Ui.CampoTexto tema = Ui.campoTexto(this, "Tema", "", "Se llena según el mentor.", InputType.TYPE_CLASS_TEXT, 1);
        tema.soloLectura();
        Ui.CampoLista mentor = Ui.campoLista(this, "Mentor *", nombres, "", "Elige…", nombre -> {
            Mentor m = Repo.mentor(nombre);
            tema.edit.setText(m != null ? m.getTema() : "");
        });
        c.addView(mentor.vista);
        c.addView(tema.vista);
        fecha = Ui.campoFecha(this, "Fecha *", fechaGuardada);
        c.addView(fecha.vista);
        Ui.CampoLista hora = Ui.campoLista(this, "Hora *", Repo.horas, "", "Elige…", null);
        c.addView(hora.vista);
        Ui.CampoTexto nota = Ui.campoTexto(this, "¿Qué quieres revisar? (opcional)", "", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 2);
        c.addView(nota.vista);

        c.addView(Ui.botonPrimario(this, "Agendar asesoría", 0, () -> {
            Mentor m = Repo.mentor(mentor.valor());
            LocalDate f = fecha.getFecha();
            String h = hora.valor();
            if (m == null || f == null || h.isEmpty()) {
                mostrarAviso(new Aviso("Faltan datos obligatorios", "Completa todos los campos antes de agendar."));
            } else if (f.isBefore(Repo.hoy())) {
                mostrarAviso(new Aviso("Fecha no válida", "La fecha de la mentoría no puede ser anterior a hoy."));
            } else if (Repo.mentorOcupado(m.getNombre(), f, h)) {
                mostrarAviso(new Aviso("Mentor no disponible",
                        m.getNombre() + " ya tiene una mentoría el " + Fechas.larga(f) + " a las " + h + ". Elige otro horario."));
            } else {
                Repo.agendar(f, h, e.getMatricula(), m, nota.valor());
                ExitoActivity.abrir(this, ExitoActivity.AGENDADA, null);
                finish();
            }
        }));
    }
}
