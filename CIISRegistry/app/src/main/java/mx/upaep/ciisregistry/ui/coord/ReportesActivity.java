package mx.upaep.ciisregistry.ui.coord;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Estudiante;
import mx.upaep.ciisregistry.data.Evidencia;
import mx.upaep.ciisregistry.data.Fechas;
import mx.upaep.ciisregistry.data.Mentoria;
import mx.upaep.ciisregistry.data.Proyecto;
import mx.upaep.ciisregistry.data.Reporte;
import mx.upaep.ciisregistry.data.Reportes;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.data.Sistema;
import mx.upaep.ciisregistry.ui.comun.Aviso;
import mx.upaep.ciisregistry.ui.comun.Colores;
import mx.upaep.ciisregistry.ui.comun.ExitoActivity;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** CoordReportes/claro. */
public class ReportesActivity extends Pantalla {

    private static final List<String> PERIODOS = Arrays.asList("Este mes", "Últimos 3 meses", "Últimos 6 meses", "Este año");
    private static final Locale ES = new Locale("es", "MX");
    private static final String CLAVE_PERIODO = "periodo";
    private static final String CLAVE_PROYECTO = "proyecto";
    private static final Aviso NO_GUARDADO = new Aviso("No se pudo guardar", "Ocurrió un problema al guardar el archivo. Inténtalo de nuevo.");

    private String periodo = "Últimos 6 meses";
    private String proyecto = "Todos";
    private LinearLayout resultados;

    @Override
    protected void crear(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            periodo = savedInstanceState.getString(CLAVE_PERIODO, periodo);
            proyecto = savedInstanceState.getString(CLAVE_PROYECTO, proyecto);
        }
        usarPantallaDesplazable();
        refrescar(); // los filtros se dibujan una vez; los resultados se redibujan al cambiar
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(CLAVE_PERIODO, periodo);
        outState.putString(CLAVE_PROYECTO, proyecto);
    }

    @Override
    protected void construir(LinearLayout c) {
        c.addView(Ui.encabezado(this, "Reportes", "Progreso de los estudiantes en sus proyectos.", "General", this::finish));

        List<String> nombres = new ArrayList<>();
        nombres.add("Todos");
        nombres.addAll(Repo.nombresProyectosActivos());
        if (!nombres.contains(proyecto)) proyecto = "Todos";

        LinearLayout filtros = Ui.tarjeta(this);
        filtros.addView(Ui.campoLista(this, "Periodo", PERIODOS, periodo, "Elige…", v -> {
            periodo = v;
            armarResultados();
        }).vista);
        filtros.addView(Ui.campoLista(this, "Proyecto", nombres, proyecto, "Elige…", v -> {
            proyecto = v;
            armarResultados();
        }).vista);
        c.addView(filtros);

        resultados = Ui.columna(this, 16);
        c.addView(resultados);
        armarResultados();
    }

    private LocalDate desde() {
        LocalDate hoy = Repo.hoy();
        switch (periodo) {
            case "Este mes":
                return hoy.withDayOfMonth(1);
            case "Últimos 3 meses":
                return hoy.minusMonths(3);
            case "Últimos 6 meses":
                return hoy.minusMonths(6);
            default:
                return hoy.withDayOfYear(1);
        }
    }

    private static String mesCorto(LocalDate m) {
        return Fechas.mayusculaInicial(m.getMonth().getDisplayName(TextStyle.SHORT, ES).replace(".", ""));
    }

    private void armarResultados() {
        LinearLayout r = resultados;
        r.removeAllViews();

        LocalDate desde = desde();
        List<Proyecto> lista = new ArrayList<>();
        for (Proyecto p : Repo.proyectosActivos()) {
            if (proyecto.equals("Todos") || p.getNombre().equals(proyecto)) lista.add(p);
        }
        List<Estudiante> alumnos = new ArrayList<>();
        List<String> matriculas = new ArrayList<>();
        for (Estudiante e : Repo.estudiantes) {
            for (Proyecto p : lista) {
                if (e.getProyectoId() != null && p.getId() == e.getProyectoId()) {
                    alumnos.add(e);
                    matriculas.add(e.getMatricula());
                    break;
                }
            }
        }
        int suma = 0;
        for (Proyecto p : lista) suma += p.getAvance();
        int promedio = lista.isEmpty() ? 0 : suma / lista.size();

        LocalDate inicioMes = Repo.hoy().withDayOfMonth(1);
        List<LocalDate> meses = new ArrayList<>();
        List<Integer> porMes = new ArrayList<>();
        for (int i = 4; i >= 0; i--) {
            LocalDate m = inicioMes.minusMonths(i);
            int n = 0;
            for (Mentoria x : Repo.mentorias) {
                if (!x.isCancelada() && !x.getFecha().isBefore(m) && x.getFecha().isBefore(m.plusMonths(1))
                        && matriculas.contains(x.getMatricula())) n++;
            }
            meses.add(m);
            porMes.add(n);
        }
        int mentoriasPeriodo = 0;
        for (Mentoria x : Repo.mentorias) {
            if (!x.isCancelada() && !x.getFecha().isBefore(desde) && matriculas.contains(x.getMatricula())) mentoriasPeriodo++;
        }

        // Resumen
        r.addView(Ui.filaDeDos(this,
                Ui.tarjetaDato(this, promedio + "%", "Avance promedio", Colores.ROJO),
                Ui.tarjetaDato(this, String.valueOf(mentoriasPeriodo), "Mentorías en el periodo", Colores.TEXTO)));

        // Avance por proyecto
        LinearLayout t1 = Ui.tarjeta(this);
        t1.addView(Ui.tituloSeccion(this, "Avance por proyecto"));
        for (Proyecto p : lista) {
            LinearLayout f = Ui.fila(this, 8);
            f.addView(Ui.texto(this, p.getNombre(), 14, Colores.TEXTO, Ui.NORMAL), Ui.peso(1));
            f.addView(Ui.texto(this, p.getAvance() + "%", 14, Colores.TEXTO, Ui.NEGRITA));
            t1.addView(f);
            t1.addView(Ui.barraAvance(this, p.getAvance(), p.getColor()));
        }
        r.addView(t1);

        // Estatus de estudiantes
        LinearLayout t2 = Ui.tarjeta(this);
        t2.addView(Ui.tituloSeccion(this, "Estatus de estudiantes"));
        String[] textos = {"Activos", "En pausa", "Baja"};
        int[] cuentas = {Repo.contarEstudiantes("Activo"), Repo.contarEstudiantes("En pausa"), Repo.contarEstudiantes("Baja")};
        int[] colores = {Colores.VERDE, Colores.AMBAR, Colores.ROJO};
        int total = Math.max(1, cuentas[0] + cuentas[1] + cuentas[2]);
        LinearLayout barra = new LinearLayout(this);
        barra.setOrientation(LinearLayout.HORIZONTAL);
        barra.setBackground(Ui.redondo(Colores.BARRA_FONDO, Ui.dp(this, 9)));
        barra.setClipToOutline(true);
        barra.setWeightSum(1f);
        for (int i = 0; i < 3; i++) {
            if (cuentas[i] == 0) continue;
            View seg = new View(this);
            seg.setBackgroundColor(colores[i]);
            barra.addView(seg, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, (float) cuentas[i] / total));
        }
        t2.addView(barra, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 18)));
        for (int i = 0; i < 3; i++) t2.addView(leyenda(textos[i] + " (" + cuentas[i] + ")", colores[i]));
        r.addView(t2);

        // Mentorías por mes
        LinearLayout t3 = Ui.tarjeta(this);
        t3.addView(Ui.tituloSeccion(this, "Mentorías por mes"));
        int max = Math.max(1, Collections.max(porMes));
        int alto = Ui.dp(this, 150);
        LinearLayout grafica = new LinearLayout(this);
        grafica.setOrientation(LinearLayout.HORIZONTAL);
        grafica.setGravity(Gravity.BOTTOM);
        for (int i = 0; i < meses.size(); i++) {
            int n = porMes.get(i);
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            col.addView(Ui.texto(this, String.valueOf(n), 13, Colores.TEXTO, Ui.NEGRITA));
            View b = new View(this);
            float radio = Ui.dp(this, 6);
            GradientDrawable fondo = new GradientDrawable();
            fondo.setColor(Colores.ROJO);
            fondo.setCornerRadii(new float[]{radio, radio, radio, radio, 0, 0, 0, 0});
            b.setBackground(fondo);
            int h = Math.round(alto * (0.75f * n / max + 0.02f));
            col.addView(b, new LinearLayout.LayoutParams(Ui.dp(this, 30), h));
            col.addView(Ui.texto(this, mesCorto(meses.get(i)), 12, Colores.SUAVE, Ui.NORMAL));
            grafica.addView(col, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1));
        }
        t3.addView(grafica, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, alto));
        r.addView(t3);

        // Progreso por estudiante
        LinearLayout t4 = Ui.tarjeta(this);
        t4.addView(Ui.tituloSeccion(this, "Progreso por estudiante"));
        if (alumnos.isEmpty()) t4.addView(Ui.textoSuave(this, "Sin estudiantes en este filtro."));
        for (Estudiante e : alumnos) {
            Proyecto p = Repo.proyecto(e.getProyectoId());
            t4.addView(Ui.filaDato(this, e.getNombre(), (p != null ? p.getAvance() : 0) + "%"));
        }
        r.addView(t4);

        final int mentoriasFinal = mentoriasPeriodo;
        r.addView(Ui.botonPrimario(this, "Descargar reporte (Excel)", R.drawable.ic_descargar,
                () -> descargar(desde, lista, alumnos, meses, porMes, mentoriasFinal)));
        r.addView(Ui.nota(this, "El archivo incluye las mismas tablas del reporte y se abre en Excel."));

        // Los mismos reportes del sitio web; cada uno se descarga como CSV (Excel)
        LinearLayout t5 = Ui.tarjeta(this);
        t5.addView(Ui.tituloSeccion(this, "Más reportes (CSV / Excel)"));
        t5.addView(Ui.nota(this, "Los mismos reportes del sitio web. Toca uno para descargarlo."));
        for (Reporte rep : Reportes.lista()) {
            List<List<String>> filas = rep.filas();
            t5.addView(Ui.itemLista(this, rep.getTitulo(), rep.getDescripcion() + " · " + (filas.size() - 1) + " filas",
                    R.drawable.ic_descargar, Colores.AMBAR, null, () -> {
                        if (filas.size() <= 1) {
                            mostrarAviso(new Aviso("Sin datos", "Este reporte no tiene información para mostrar."));
                        } else {
                            guardar(rep.archivo(), filas);
                        }
                    }));
        }
        r.addView(t5);
    }

    private void descargar(LocalDate desde, List<Proyecto> lista, List<Estudiante> alumnos,
                           List<LocalDate> meses, List<Integer> porMes, int mentoriasPeriodo) {
        int evidenciasPeriodo = 0;
        for (Proyecto p : lista) {
            for (Evidencia ev : p.getEvidencias()) {
                if (!ev.getFecha().isBefore(desde)) evidenciasPeriodo++;
            }
        }
        if (lista.isEmpty() || alumnos.isEmpty() || (mentoriasPeriodo == 0 && evidenciasPeriodo == 0)) {
            mostrarAviso(new Aviso("Sin datos para el periodo", "No hay avances registrados en el periodo elegido."));
            return;
        }
        LocalDate hoy = Repo.hoy();
        String mes = hoy.getMonth().getDisplayName(TextStyle.SHORT, ES).replace(".", "").toLowerCase(ES);
        List<List<String>> filas = new ArrayList<>();
        filas.add(Arrays.asList("Reporte de progreso CIIS", "Periodo: " + periodo, "Generado: " + Fechas.larga(hoy)));
        filas.add(Collections.emptyList());
        filas.add(Arrays.asList("Proyecto", "ODS", "Estatus", "Avance %", "Objetivos cumplidos", "Objetivos totales"));
        for (Proyecto p : lista) {
            filas.add(Arrays.asList(p.getNombre(), p.getOds(), p.getEstatus().getTexto(), String.valueOf(p.getAvance()),
                    String.valueOf(p.getHechos()), String.valueOf(p.getObjetivos().size())));
        }
        filas.add(Collections.emptyList());
        filas.add(Arrays.asList("Matrícula", "Estudiante", "Proyecto", "Rol", "Estatus", "Avance %"));
        for (Estudiante e : alumnos) {
            Proyecto p = Repo.proyecto(e.getProyectoId());
            filas.add(Arrays.asList(e.getMatricula(), e.getNombre(), p != null ? p.getNombre() : "", e.getRol(), e.getEstatus(),
                    String.valueOf(p != null ? p.getAvance() : 0)));
        }
        filas.add(Collections.emptyList());
        filas.add(Arrays.asList("Mes", "Mentorías"));
        for (int i = 0; i < meses.size(); i++) {
            LocalDate m = meses.get(i);
            filas.add(Arrays.asList(m.getMonth().getDisplayName(TextStyle.FULL, ES) + " " + m.getYear(), String.valueOf(porMes.get(i))));
        }
        guardar("reporte_progreso_" + mes + hoy.getYear() + ".csv", filas);
    }

    private void guardar(String nombre, List<List<String>> filas) {
        String archivo = Sistema.guardarReporteCsv(this, nombre, filas);
        if (archivo != null) ExitoActivity.abrir(this, ExitoActivity.REPORTE, archivo);
        else mostrarAviso(NO_GUARDADO);
    }

    private View leyenda(String texto, int color) {
        LinearLayout f = Ui.fila(this, 8);
        View punto = new View(this);
        punto.setBackground(Ui.circulo(color));
        f.addView(punto, new LinearLayout.LayoutParams(Ui.dp(this, 10), Ui.dp(this, 10)));
        TextView t = Ui.texto(this, texto, 14, Colores.TEXTO, Ui.NORMAL);
        f.addView(t);
        return f;
    }
}
