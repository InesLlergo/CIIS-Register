package mx.upaep.ciisregistry.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* =====================================================================
   Reportes descargables: los mismos que ofrece el sitio web (coord/reportes.php).
   Cada reporte es una tabla (filas y columnas) que se guarda como CSV y se abre en Excel.
   ===================================================================== */
public final class Reportes {

    private Reportes() {
    }

    public static List<Reporte> lista() {
        List<Reporte> lista = new ArrayList<>();
        lista.add(new Reporte("avance", "Avance por objetivos",
                "Porcentaje de objetivos cumplidos y evidencias por proyecto.", Reportes::avance));
        lista.add(new Reporte("proyectos", "Proyectos operativos",
                "Comunidad, beneficiarios, integrantes y aliados de cada proyecto.", Reportes::proyectos));
        lista.add(new Reporte("estudiantes", "Resumen de estudiantes",
                "Programa, proyecto y mentorías de cada estudiante.", Reportes::estudiantes));
        lista.add(new Reporte("mentores", "Mentorías por mentor",
                "Total de mentorías y estudiantes atendidos por cada mentor.", Reportes::mentores));
        lista.add(new Reporte("implementaciones", "Implementaciones",
                "Lo que registraron los alumnos: actividad, lugar, fecha y beneficiarios.", Reportes::implementaciones));
        return lista;
    }

    private static List<List<String>> avance() {
        List<List<String>> filas = new ArrayList<>();
        filas.add(Arrays.asList("Proyecto", "ODS", "Estatus", "Objetivos", "Cumplidos", "Avance %", "Evidencias"));
        List<Proyecto> ordenados = new ArrayList<>(Repo.proyectos);
        ordenados.sort(Comparator.comparing(Proyecto::getNombre));
        for (Proyecto p : ordenados) {
            filas.add(Arrays.asList(p.getNombre(), p.getOds(), p.getEstatus().getTexto(),
                    String.valueOf(p.getObjetivos().size()), String.valueOf(p.getHechos()),
                    String.valueOf(p.getAvance()), String.valueOf(p.getEvidencias().size())));
        }
        return filas;
    }

    private static List<List<String>> proyectos() {
        List<List<String>> filas = new ArrayList<>();
        filas.add(Arrays.asList("Proyecto", "Comunidad", "Municipio", "Beneficiarios", "Integrantes", "Aliados", "Inicio", "Fin", "Estatus"));
        for (Proyecto p : Repo.proyectos) {
            StringBuilder aliados = new StringBuilder();
            for (Aliado a : Repo.aliadosDe(p)) {
                if (aliados.length() > 0) aliados.append("; ");
                aliados.append(a.getNombre());
            }
            filas.add(Arrays.asList(p.getNombre(), p.getComunidad(), p.getMunicipio(), String.valueOf(p.getBeneficiarios()),
                    String.valueOf(Repo.integrantes(p).size()), aliados.toString(), p.getInicio().toString(),
                    p.getFin() != null ? p.getFin().toString() : "", p.getEstatus().getTexto()));
        }
        return filas;
    }

    private static List<List<String>> estudiantes() {
        List<List<String>> filas = new ArrayList<>();
        filas.add(Arrays.asList("Matrícula", "Nombre", "Correo", "Programa", "Estatus", "Proyecto", "Rol", "Mentorías"));
        List<Estudiante> ordenados = new ArrayList<>(Repo.estudiantes);
        ordenados.sort(Comparator.comparing(Estudiante::getMatricula));
        for (Estudiante e : ordenados) {
            Proyecto p = Repo.proyecto(e.getProyectoId());
            filas.add(Arrays.asList(e.getMatricula(), e.getNombre(), e.getCorreo(), e.getPrograma(), e.getEstatus(),
                    p != null ? p.getNombre() : "", e.getRol(), String.valueOf(Repo.mentoriasDe(e.getMatricula()).size())));
        }
        return filas;
    }

    private static List<List<String>> mentores() {
        List<List<String>> filas = new ArrayList<>();
        filas.add(Arrays.asList("Mentor", "Tema", "Total de mentorías", "Estudiantes atendidos"));
        for (Mentor m : Repo.mentores) {
            int total = 0;
            Set<String> atendidos = new HashSet<>();
            for (Mentoria mt : Repo.mentorias) {
                if (mt.getMentor().equals(m.getNombre()) && !mt.isCancelada()) {
                    total++;
                    atendidos.add(mt.getMatricula());
                }
            }
            filas.add(Arrays.asList(m.getNombre(), m.getTema(), String.valueOf(total), String.valueOf(atendidos.size())));
        }
        return filas;
    }

    private static List<List<String>> implementaciones() {
        List<List<String>> filas = new ArrayList<>();
        filas.add(Arrays.asList("Proyecto", "Fecha", "Tipo", "Actividad", "Lugar", "Beneficiarios", "Alumno", "Comentario"));
        List<Implementacion> ordenadas = new ArrayList<>(Repo.implementaciones);
        ordenadas.sort(Comparator.comparing(Implementacion::getFecha).reversed());
        for (Implementacion i : ordenadas) {
            Proyecto p = Repo.proyecto(i.getProyectoId());
            Estudiante e = Repo.estudiante(i.getMatricula());
            filas.add(Arrays.asList(p != null ? p.getNombre() : "", i.getFecha().toString(), i.getTipo(), i.getActividad(),
                    i.getLugar(), String.valueOf(i.getBeneficiarios()), e != null ? e.getNombre() : i.getMatricula(),
                    i.getComentario()));
        }
        return filas;
    }
}
