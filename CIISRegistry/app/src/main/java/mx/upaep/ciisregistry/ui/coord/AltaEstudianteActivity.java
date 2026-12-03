package mx.upaep.ciisregistry.ui.coord;

import android.text.InputFilter;
import android.text.InputType;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import mx.upaep.ciisregistry.data.Estudiante;
import mx.upaep.ciisregistry.data.Proyecto;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.ui.comun.Aviso;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** AltaEstudiante/claro. */
public class AltaEstudianteActivity extends Formulario {

    private static final String SIN_PROYECTO = "Sin proyecto por ahora";

    @Override
    protected String titulo() {
        return "Alta de estudiante";
    }

    @Override
    protected String subtitulo() {
        return "Llena los datos para registrar a un estudiante.";
    }

    @Override
    protected String tipo() {
        return "estudiante";
    }

    @Override
    protected void campos(LinearLayout c) {
        c.addView(Ui.tituloSeccion(this, "Datos personales"));
        Ui.CampoTexto matricula = Ui.campoTexto(this, "Matrícula *", "", "Inicia con A y hasta 9 números. Ej. A0375.",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS, 1);
        matricula.edit.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
        c.addView(matricula.vista);
        Ui.CampoTexto nombre = Ui.campoTexto(this, "Nombre completo *", "", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, 1);
        c.addView(nombre.vista);
        Ui.CampoTexto correo = Ui.campoTexto(this, "Correo institucional *", "", "Con este correo el estudiante activará su cuenta.",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, 1);
        c.addView(correo.vista);
        Ui.CampoTexto generacion = Ui.campoTexto(this, "Generación de ingreso *", String.valueOf(Repo.hoy().getYear()), null,
                InputType.TYPE_CLASS_NUMBER, 1);
        generacion.edit.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        c.addView(generacion.vista);
        Ui.CampoLista programa = Ui.campoLista(this, "Programa *", Repo.programas, "", "Elige…", null);
        c.addView(programa.vista);

        c.addView(Ui.tituloSeccion(this, "Seguimiento"));
        Ui.CampoLista frecuencia = Ui.campoLista(this, "Frecuencia de sesión *", Repo.frecuencias, "", "Elige…", null);
        c.addView(frecuencia.vista);
        Ui.CampoLista estatus = Ui.campoLista(this, "Estatus *", Arrays.asList("Activo", "En pausa"), "Activo", "Elige…", null);
        c.addView(estatus.vista);
        String coord = Repo.coordinador.getNombre();
        c.addView(Ui.campoLista(this, "Persona de acompañamiento", Collections.singletonList(coord), coord, "Elige…", null).vista);

        c.addView(Ui.tituloSeccion(this, "Proyecto"));
        List<String> proyectos = new ArrayList<>();
        proyectos.add(SIN_PROYECTO);
        proyectos.addAll(Repo.nombresProyectosActivos());
        Ui.CampoLista proyecto = Ui.campoLista(this, "Proyecto (opcional)", proyectos, "", "Elige…", null);
        c.addView(proyecto.vista);
        Ui.CampoLista rol = Ui.campoLista(this, "Rol en el proyecto", Repo.rolesProyecto, "", "Elige…", null);
        c.addView(rol.vista);
        c.addView(Ui.nota(this, "El coordinador queda asignado automáticamente como persona de acompañamiento."));

        c.addView(Ui.botonPrimario(this, "Registrar estudiante", 0, () -> {
            String m = matricula.valor().trim();
            Proyecto p = Repo.proyectoActivoPorNombre(proyecto.valor());
            if (m.isEmpty() || vacio(nombre.valor()) || vacio(correo.valor()) || generacion.valor().isEmpty()
                    || programa.valor().isEmpty() || frecuencia.valor().isEmpty()) {
                mostrarAviso(FALTAN);
            } else if (!m.matches("A[0-9]{1,9}")) {
                mostrarAviso(new Aviso("Matrícula no válida", "La matrícula debe iniciar con A y tener hasta 9 números. Ej. A0375."));
            } else if (Repo.estudiante(m) != null) {
                mostrarAviso(new Aviso("Matrícula ya registrada", "Ya existe un estudiante con la matrícula " + m + "."));
            } else if (!correoValido(correo.valor())) {
                mostrarAviso(new Aviso("Correo no válido", "Escribe un correo válido, por ejemplo nombre@upaep.mx."));
            } else if (Repo.correoEnUso(correo.valor())) {
                mostrarAviso(new Aviso("Correo ya registrado", "Ese correo ya pertenece a otra persona."));
            } else if (p != null && rol.valor().isEmpty()) {
                mostrarAviso(new Aviso("Falta el rol", "Elige el rol del estudiante en el proyecto."));
            } else {
                Repo.registrarEstudiante(new Estudiante(m, nombre.valor().trim(), correo.valor().trim(), programa.valor(),
                        Integer.parseInt(generacion.valor()), frecuencia.valor(), estatus.valor(),
                        p != null ? p.getId() : null, p != null ? rol.valor() : ""));
                exito();
            }
        }));
    }
}
