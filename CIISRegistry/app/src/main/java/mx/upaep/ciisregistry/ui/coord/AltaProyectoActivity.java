package mx.upaep.ciisregistry.ui.coord;

import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Estudiante;
import mx.upaep.ciisregistry.data.Proyecto;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.ui.comun.Aviso;
import mx.upaep.ciisregistry.ui.comun.Colores;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** AltaProyecto/claro. */
public class AltaProyectoActivity extends Formulario {

    private static final String CLAVE_INTEGRANTES = "integrantes";
    private static final String CLAVE_INICIO = "inicio";
    private static final String CLAVE_FIN = "fin";

    private final List<Estudiante> integrantes = new ArrayList<>();
    private LocalDate inicioGuardado, finGuardado;
    private Ui.CampoFecha inicio, fin;
    private LinearLayout seccionIntegrantes;

    @Override
    protected String titulo() {
        return "Alta de proyecto";
    }

    @Override
    protected String subtitulo() {
        return "Crea un proyecto y asigna a los estudiantes.";
    }

    @Override
    protected String tipo() {
        return "proyecto";
    }

    @Override
    protected void crear(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            ArrayList<String> ms = savedInstanceState.getStringArrayList(CLAVE_INTEGRANTES);
            if (ms != null) {
                for (String m : ms) {
                    Estudiante e = Repo.estudiante(m);
                    if (e != null) integrantes.add(e);
                }
            }
            String i = savedInstanceState.getString(CLAVE_INICIO);
            String f = savedInstanceState.getString(CLAVE_FIN);
            if (i != null) inicioGuardado = LocalDate.parse(i);
            if (f != null) finGuardado = LocalDate.parse(f);
        }
        super.crear(savedInstanceState);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        ArrayList<String> ms = new ArrayList<>();
        for (Estudiante e : integrantes) ms.add(e.getMatricula());
        outState.putStringArrayList(CLAVE_INTEGRANTES, ms);
        if (inicio != null && inicio.getFecha() != null) outState.putString(CLAVE_INICIO, inicio.getFecha().toString());
        if (fin != null && fin.getFecha() != null) outState.putString(CLAVE_FIN, fin.getFecha().toString());
    }

    @Override
    protected void campos(LinearLayout c) {
        c.addView(Ui.tituloSeccion(this, "Datos del proyecto"));
        Ui.CampoTexto nombre = Ui.campoTexto(this, "Nombre del proyecto *", "", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 1);
        nombre.edit.setFilters(new InputFilter[]{new InputFilter.LengthFilter(50)});
        c.addView(nombre.vista);
        Ui.CampoTexto descripcion = Ui.campoTexto(this, "Descripción breve *", "", "Máximo 50 caracteres.",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 1);
        descripcion.edit.setFilters(new InputFilter[]{new InputFilter.LengthFilter(50)});
        c.addView(descripcion.vista);
        Ui.CampoLista ods = Ui.campoLista(this, "ODS *", Repo.ods, "", "Elige…", null);
        c.addView(ods.vista);
        Ui.CampoLista saps = Ui.campoLista(this, "Clasificación SAPS *", Repo.clasificacionesSaps, "", "Elige…", null);
        c.addView(saps.vista);

        c.addView(Ui.tituloSeccion(this, "Implementación"));
        Ui.CampoTexto comunidad = Ui.campoTexto(this, "Comunidad *", "", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, 1);
        c.addView(comunidad.vista);
        Ui.CampoTexto municipio = Ui.campoTexto(this, "Municipio *", "", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, 1);
        c.addView(municipio.vista);
        Ui.CampoTexto beneficiarios = Ui.campoTexto(this, "Beneficiarios esperados *", "", null, InputType.TYPE_CLASS_NUMBER, 1);
        c.addView(beneficiarios.vista);
        inicio = Ui.campoFecha(this, "Fecha de inicio *", inicioGuardado);
        c.addView(inicio.vista);
        fin = Ui.campoFecha(this, "Fecha de fin (opcional)", finGuardado);
        c.addView(fin.vista);

        c.addView(Ui.tituloSeccion(this, "Integrantes"));
        seccionIntegrantes = Ui.columna(this, 12);
        c.addView(seccionIntegrantes);
        armarIntegrantes();
        c.addView(Ui.nota(this, "Cada estudiante solo puede estar en un proyecto. El primero será el líder del equipo."));

        c.addView(Ui.botonPrimario(this, "Registrar proyecto", 0, () -> {
            LocalDate i = inicio.getFecha();
            LocalDate f = fin.getFecha();
            String n = nombre.valor().trim();
            boolean repetido = false;
            for (Proyecto p : Repo.proyectos) {
                if (p.getNombre().equalsIgnoreCase(n)) repetido = true;
            }
            if (n.isEmpty() || vacio(descripcion.valor()) || ods.valor().isEmpty() || saps.valor().isEmpty()
                    || vacio(comunidad.valor()) || vacio(municipio.valor()) || beneficiarios.valor().isEmpty() || i == null) {
                mostrarAviso(FALTAN);
            } else if (repetido) {
                mostrarAviso(new Aviso("Proyecto ya registrado", "Ya existe un proyecto con ese nombre en el sistema."));
            } else if (f != null && !f.isAfter(i)) {
                mostrarAviso(new Aviso("Fechas no válidas", "La fecha de fin debe ser posterior a la fecha de inicio."));
            } else if (integrantes.isEmpty()) {
                mostrarAviso(new Aviso("Faltan integrantes", "Agrega al menos un estudiante al proyecto."));
            } else {
                int b;
                try {
                    b = Integer.parseInt(beneficiarios.valor());
                } catch (NumberFormatException ex) {
                    b = 0;
                }
                List<String> ms = new ArrayList<>();
                for (Estudiante e : integrantes) ms.add(e.getMatricula());
                Repo.agregarProyecto(n, descripcion.valor().trim(), ods.valor(), saps.valor(), comunidad.valor().trim(),
                        municipio.valor().trim(), b, i, f, ms);
                exito();
            }
        }));
    }

    /** Lista de estudiantes por agregar y los integrantes ya elegidos (se redibuja al agregar o quitar). */
    private void armarIntegrantes() {
        LinearLayout s = seccionIntegrantes;
        s.removeAllViews();
        // Se listan todos los estudiantes activos; si uno ya tiene proyecto, se avisa al agregarlo (como en ciis-web).
        Map<String, Estudiante> candidatos = new LinkedHashMap<>();
        for (Estudiante e : Repo.estudiantes) {
            if (!e.isActivo() || integrantes.contains(e)) continue;
            Proyecto p = Repo.proyecto(e.getProyectoId());
            candidatos.put(e.getMatricula() + " — " + e.getNombre() + (p != null ? " · " + p.getNombre() : ""), e);
        }
        Ui.CampoLista elegido = Ui.campoLista(this, "Estudiante", new ArrayList<>(candidatos.keySet()), "",
                candidatos.isEmpty() ? "No hay estudiantes activos" : "Elige…", null);
        s.addView(elegido.vista);
        s.addView(Ui.botonSecundario(this, "Agregar integrante", 0, () -> {
            Estudiante e = candidatos.get(elegido.valor());
            Proyecto otro = e != null ? Repo.proyecto(e.getProyectoId()) : null;
            if (e == null) {
                mostrarAviso(new Aviso("Elige un estudiante", "Selecciona al estudiante que quieres agregar."));
            } else if (otro != null) {
                mostrarAviso(new Aviso("El estudiante ya tiene proyecto", e.getNombre() + " ya participa en «" + otro.getNombre() + "»."));
            } else {
                integrantes.add(e);
                armarIntegrantes();
            }
        }));
        for (int i = 0; i < integrantes.size(); i++) {
            Estudiante e = integrantes.get(i);
            ImageButton quitar = new ImageButton(this);
            quitar.setImageResource(R.drawable.ic_cerrar);
            quitar.setColorFilter(Colores.SUAVE);
            quitar.setBackground(null);
            quitar.setContentDescription("Quitar");
            quitar.setOnClickListener(v -> {
                integrantes.remove(e);
                armarIntegrantes();
            });
            s.addView(Ui.itemLista(this, e.getNombre(),
                    (i == 0 ? "Líder de equipo · " : "Integrante · ") + e.getMatricula(),
                    R.drawable.ic_escuela, Colores.ROJO, quitar, null));
        }
    }
}
