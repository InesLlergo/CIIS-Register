package mx.upaep.ciisregistry.ui.coord;

import android.os.Bundle;
import android.widget.LinearLayout;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Estatus;
import mx.upaep.ciisregistry.data.Estudiante;
import mx.upaep.ciisregistry.data.Fechas;
import mx.upaep.ciisregistry.data.Mentoria;
import mx.upaep.ciisregistry.data.Proyecto;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.ui.comun.Colores;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.ProyectoDetalleActivity;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** SesiónCoord / CoordProyectos / CoordRegistro: página del coordinador con 3 pestañas. */
public class CoordActivity extends Pantalla {

    private static final String CLAVE_FILTRO = "filtro";
    private String filtro = "Todos";

    /** Activity del formulario de alta según el tipo ("estudiante", "aliado", "mentor", "proyecto", "mentoria"). */
    public static Class<?> claseAlta(String tipo) {
        switch (tipo) {
            case "aliado":
                return AltaAliadoActivity.class;
            case "mentor":
                return AltaMentorActivity.class;
            case "proyecto":
                return AltaProyectoActivity.class;
            case "mentoria":
                return AsignarMentoriaActivity.class;
            default:
                return AltaEstudianteActivity.class;
        }
    }

    @Override
    protected void crear(Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            pestana = 1; // empieza en "General"
        } else {
            filtro = savedInstanceState.getString(CLAVE_FILTRO, "Todos");
        }
        usarPantallaSesion("coordinador", new String[]{"Proyectos", "General", "Registro"});
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(CLAVE_FILTRO, filtro);
    }

    @Override
    protected boolean reconstruirAlVolver() {
        return true;
    }

    @Override
    protected void construir(LinearLayout c) {
        switch (pestana) {
            case 0:
                proyectos(c);
                break;
            case 1:
                general(c);
                break;
            default:
                registro(c);
        }
    }

    private void general(LinearLayout c) {
        List<Proyecto> activos = Repo.proyectosActivos();
        int suma = 0;
        for (Proyecto p : activos) suma += p.getAvance();
        int promedio = activos.isEmpty() ? 0 : suma / activos.size();
        LocalDate mes = Repo.hoy().withDayOfMonth(1);

        c.addView(Ui.encabezado(this, "Hola, " + Repo.coordinador.getNombre().split(" ")[1], Repo.coordinador.getPuesto(), null, null));
        c.addView(Ui.filaDeDos(this,
                Ui.tarjetaDato(this, String.valueOf(activos.size()), "Proyectos activos", Colores.ROJO),
                Ui.tarjetaDato(this, String.valueOf(Repo.contarEstudiantes("Activo")), "Estudiantes activos", Colores.TEXTO)));
        c.addView(Ui.filaDeDos(this,
                Ui.tarjetaDato(this, String.valueOf(Repo.aliados.size()), "Aliados", Colores.TEXTO),
                Ui.tarjetaDato(this, promedio + "%", "Avance promedio", Colores.TEXTO)));

        LinearLayout t = Ui.tarjeta(this);
        t.addView(Ui.tituloSeccion(this, "Próximas mentorías"));
        List<Mentoria> prox = Repo.proximasMentorias();
        if (prox.isEmpty()) t.addView(Ui.textoSuave(this, "No hay mentorías próximas."));
        for (Mentoria m : prox.subList(0, Math.min(3, prox.size()))) {
            Estudiante e = Repo.estudiante(m.getMatricula());
            t.addView(Ui.itemLista(this, Fechas.larga(m.getFecha()) + " · " + m.getHora(),
                    (e != null ? e.getNombre() : m.getMatricula()) + " con " + m.getMentor(),
                    R.drawable.ic_evento, Colores.AMBAR, null, null));
        }
        int esteMes = 0;
        for (Mentoria m : Repo.mentorias) {
            if (!m.isCancelada() && !m.getFecha().isBefore(mes) && m.getFecha().isBefore(mes.plusMonths(1))) esteMes++;
        }
        t.addView(Ui.nota(this, "Mentorías este mes: " + esteMes));
        c.addView(t);

        c.addView(Ui.botonPrimario(this, "Ver reportes", R.drawable.ic_reporte, () -> abrir(ReportesActivity.class)));
        c.addView(Ui.botonSecundario(this, "Asignar mentoría", R.drawable.ic_evento, () -> abrir(AsignarMentoriaActivity.class)));
    }

    private void proyectos(LinearLayout c) {
        List<String> opciones = new ArrayList<>();
        opciones.add("Todos");
        for (Estatus e : Estatus.values()) opciones.add(e.getTexto());

        c.addView(Ui.encabezado(this, "Proyectos", Repo.proyectosActivos().size() + " proyectos activos", null, null));
        c.addView(Ui.campoLista(this, "Filtrar por estatus", opciones, filtro, "Elige…", v -> {
            filtro = v;
            refrescar();
        }).vista);

        List<Proyecto> lista = new ArrayList<>();
        for (Proyecto p : Repo.proyectos) {
            if (filtro.equals("Todos") || p.getEstatus().getTexto().equals(filtro)) lista.add(p);
        }
        lista.sort((a, b) -> Boolean.compare(a.isArchivado(), b.isArchivado())); // archivados al final
        for (Proyecto p : lista) {
            c.addView(Ui.tarjetaProyecto(this, p, () -> ProyectoDetalleActivity.abrir(this, p.getId(), true), null));
        }
    }

    private void registro(LinearLayout c) {
        c.addView(Ui.encabezado(this, "Registro", "¿Qué deseas dar de alta?", null, null));
        c.addView(Ui.itemLista(this, "Estudiante", "Registra a un estudiante y su seguimiento",
                R.drawable.ic_escuela, Colores.ROJO, null, () -> abrir(AltaEstudianteActivity.class)));
        c.addView(Ui.itemLista(this, "Aliado", "Organización que apoya proyectos",
                R.drawable.ic_grupo, Colores.AZUL, null, () -> abrir(AltaAliadoActivity.class)));
        c.addView(Ui.itemLista(this, "Mentor", "Mentor y su tema de mentoría",
                R.drawable.ic_persona_agregar, Colores.VERDE, null, () -> abrir(AltaMentorActivity.class)));
        c.addView(Ui.itemLista(this, "Proyecto", "Crea un proyecto con sus integrantes",
                R.drawable.ic_carpeta, Colores.AMBAR, null, () -> abrir(AltaProyectoActivity.class)));
        c.addView(Ui.itemLista(this, "Asignar mentoría", "Agenda una mentoría a un estudiante",
                R.drawable.ic_evento, Colores.MORADO, null, () -> abrir(AsignarMentoriaActivity.class)));
    }
}
