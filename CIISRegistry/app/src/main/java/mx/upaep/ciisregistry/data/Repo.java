package mx.upaep.ciisregistry.data;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* =====================================================================
   Datos del prototipo. Los datos de ejemplo viven en memoria; lo que registra
   la coordinación (alumnos, aliados, proyectos y cuentas) y las implementaciones de los alumnos
   se guardan en la base SQLite del teléfono (ver BaseDatos.java y Almacen.java).
   Para conectarlo a la base "ciis", reemplaza Repo por llamadas a una API.

   Todo es estático: hay un solo Repo para toda la app (como un "singleton").
   ===================================================================== */
public final class Repo {

    private Repo() {
    }

    public static LocalDate hoy() {
        return LocalDate.now();
    }

    public static final Coordinador coordinador = new Coordinador(
            "Mtra. Laura Gómez Díaz", "Coordinadora de Innovación Social", "CIIS", "laura.gomez@upaep.mx");

    public static final List<Proyecto> proyectos = new ArrayList<>();
    public static final List<Estudiante> estudiantes = new ArrayList<>();
    public static final List<Aliado> aliados = new ArrayList<>();
    public static final List<Mentor> mentores = new ArrayList<>();
    public static final List<Mentoria> mentorias = new ArrayList<>();
    public static final List<Implementacion> implementaciones = new ArrayList<>();

    /** Alumnos y aliados que registró la coordinación. Entran después de activar su cuenta.
     *  Las cuentas de coordinación (coordi01 y coordi02) están en la tabla "usuarios" (BaseDatos.onCreate). */
    public static final List<Cuenta> cuentas = new ArrayList<>();

    /** Programas institucionales: los mismos de la tabla "programa" de la base ciis (sitio web). */
    public static final List<String> programas = Arrays.asList(
            "BL-UAF", "UAF", "BL", "Beca Liderazgo", "Voluntaria", "Voluntario", "Voluntarios", "Sin programa");
    public static final List<String> frecuencias = Arrays.asList("Semanal", "Quincenal", "Mensual");
    public static final List<String> rolesProyecto = Arrays.asList("Líder de equipo", "Integrante", "Becario", "Voluntario", "Apoyo");
    public static final List<String> tiposAliado = Arrays.asList("Empresa", "Fundación", "Escuela", "Gobierno", "Institución", "OSC", "Área interna");
    public static final List<String> ods = new ArrayList<>();
    public static final List<String> clasificacionesSaps = Arrays.asList(
            "Gestión de impacto social", "Salud comunitaria y bienestar", "Innovación educativa comunitaria",
            "Desarrollo humano y social", "Trabajo y competitividad sostenible", "Bioética y ciencias de la vida");
    public static final List<String> horas = Arrays.asList("09:00", "10:00", "11:00", "12:00", "13:00", "16:00", "17:00", "18:00");
    public static final List<String> tiposImplementacion = Arrays.asList(
            "Taller", "Visita a la comunidad", "Entrega de materiales", "Reunión con beneficiarios", "Otra actividad");

    /* ---------- Sesión actual ---------- */

    private static Rol rol = null;
    private static String correoSesion = "";
    private static String matriculaSesion = "";
    private static int aliadoSesion = 0;

    /** Última mentoría agendada (para ofrecer "Agregar a Calendar"). */
    private static Mentoria ultimaMentoria = null;

    public static Rol getRol() {
        return rol;
    }

    public static String getCorreoSesion() {
        return correoSesion;
    }

    public static Mentoria getUltimaMentoria() {
        return ultimaMentoria;
    }

    /* ---------- Cuentas e inicio de sesión ---------- */

    /** Busca la cuenta en la tabla "usuarios" de SQLite (SELECT ... WHERE correo = ?). */
    public static Cuenta cuenta(String correo) {
        BaseDatos db = Almacen.base();
        String[] fila = db != null ? db.buscarUsuario(correo) : null;
        if (fila != null) return Almacen.cuentaDeFila(fila);
        return cuentaEnMemoria(correo);
    }

    private static Cuenta cuentaEnMemoria(String correo) {
        for (Cuenta c : cuentas) {
            if (c.getCorreo().equalsIgnoreCase(correo.trim())) return c;
        }
        return null;
    }

    /** ¿Ese correo ya lo usa alguien (cuenta, estudiante o aliado)? */
    public static boolean correoEnUso(String correo) {
        String c = correo.trim();
        if (cuenta(c) != null) return true;
        for (Estudiante e : estudiantes) {
            if (e.getCorreo().equalsIgnoreCase(c)) return true;
        }
        for (Aliado a : aliados) {
            if (a.getCorreo().equalsIgnoreCase(c)) return true;
        }
        return false;
    }

    /** Un alumno solo puede entrar si su registro está Activo. */
    private static boolean cuentaHabilitada(Cuenta c) {
        if (c.getRol() != Rol.ALUMNO) return true;
        Estudiante e = estudiante(c.getRef());
        return e != null && e.isActivo();
    }

    /** Inicio de sesión: consulta el correo en la tabla "usuarios" y compara la contraseña con su hash. */
    public static ResultadoLogin iniciarSesion(String correo, String contrasena) {
        Cuenta c = cuenta(correo);
        if (c == null) return ResultadoLogin.INCORRECTO;
        if (!c.isActiva()) return ResultadoLogin.SIN_ACTIVAR;
        if (!Claves.coincide(contrasena, c)) return ResultadoLogin.INCORRECTO;
        if (!cuentaHabilitada(c)) return ResultadoLogin.INACTIVA;
        correoSesion = c.getCorreo();
        switch (c.getRol()) {
            case ALUMNO:
                matriculaSesion = c.getRef();
                break;
            case ALIADO:
                aliadoSesion = Integer.parseInt(c.getRef());
                break;
            default:
                break;
        }
        rol = c.getRol();
        return ResultadoLogin.OK;
    }

    /** Primer paso de "Activa tu cuenta": revisa que la coordinación haya registrado ese correo. */
    public static ResultadoActivar puedeActivar(String correo) {
        Cuenta c = cuentaEnMemoria(correo);
        if (c == null) return ResultadoActivar.NO_REGISTRADO;
        if (c.isActiva()) return ResultadoActivar.YA_ACTIVA;
        if (!cuentaHabilitada(c)) return ResultadoActivar.INACTIVA;
        return ResultadoActivar.OK;
    }

    /** Segundo paso: guarda la contraseña nueva (como hash). */
    public static ResultadoActivar activarCuenta(String correo, String contrasena) {
        ResultadoActivar r = puedeActivar(correo);
        if (r != ResultadoActivar.OK) return r;
        Cuenta c = cuentaEnMemoria(correo);
        String sal = Claves.nuevaSal();
        c.setSal(sal);
        c.setHash(Claves.hash(contrasena, sal));
        Almacen.guardarCuenta(c); // actualiza la fila en la tabla "usuarios"
        return ResultadoActivar.OK;
    }

    public static void cerrarSesion() {
        rol = null;
        correoSesion = "";
    }

    /** El alumno que inició sesión. */
    public static Estudiante getAlumno() {
        return estudiante(matriculaSesion);
    }

    /** El aliado que inició sesión. */
    public static Aliado getAliado() {
        for (Aliado a : aliados) {
            if (a.getId() == aliadoSesion) return a;
        }
        return null;
    }

    /* ---------- Consultas ---------- */

    public static Proyecto proyecto(Integer id) {
        if (id == null) return null;
        for (Proyecto p : proyectos) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    public static List<Estudiante> integrantes(Proyecto p) {
        List<Estudiante> lista = new ArrayList<>();
        for (Estudiante e : estudiantes) {
            if (e.getProyectoId() != null && e.getProyectoId() == p.getId()) lista.add(e);
        }
        return lista;
    }

    public static int integrantesActivos(Proyecto p) {
        int n = 0;
        for (Estudiante e : integrantes(p)) {
            if (e.isActivo()) n++;
        }
        return n;
    }

    public static List<Aliado> aliadosDe(Proyecto p) {
        List<Aliado> lista = new ArrayList<>();
        for (Aliado a : aliados) {
            if (a.apoya(p.getId())) lista.add(a);
        }
        return lista;
    }

    /** Proyectos que apoya el aliado. */
    public static List<Proyecto> proyectosDe(Aliado a) {
        List<Proyecto> lista = new ArrayList<>();
        for (Proyecto p : proyectos) {
            if (a.apoya(p.getId())) lista.add(p);
        }
        return lista;
    }

    /** Mentorías no canceladas del estudiante, de la más antigua a la más nueva. */
    public static List<Mentoria> mentoriasDe(String matricula) {
        List<Mentoria> lista = new ArrayList<>();
        for (Mentoria m : mentorias) {
            if (m.getMatricula().equals(matricula) && !m.isCancelada()) lista.add(m);
        }
        lista.sort(Comparator.comparing(Mentoria::getFecha));
        return lista;
    }

    public static List<Mentoria> mentoriasDeProyecto(Proyecto p) {
        List<Mentoria> lista = new ArrayList<>();
        for (Mentoria m : mentorias) {
            if (m.isCancelada()) continue;
            Estudiante e = estudiante(m.getMatricula());
            if (e != null && e.getProyectoId() != null && e.getProyectoId() == p.getId()) lista.add(m);
        }
        return lista;
    }

    public static List<Mentoria> proximasMentorias() {
        List<Mentoria> lista = new ArrayList<>();
        for (Mentoria m : mentorias) {
            if (!m.isCancelada() && !m.getFecha().isBefore(hoy())) lista.add(m);
        }
        lista.sort(Comparator.comparing(Mentoria::getFecha));
        return lista;
    }

    public static List<Proyecto> proyectosActivos() {
        List<Proyecto> lista = new ArrayList<>();
        for (Proyecto p : proyectos) {
            if (!p.isArchivado()) lista.add(p);
        }
        return lista;
    }

    public static List<String> nombresProyectosActivos() {
        List<String> nombres = new ArrayList<>();
        for (Proyecto p : proyectosActivos()) nombres.add(p.getNombre());
        return nombres;
    }

    public static Proyecto proyectoActivoPorNombre(String nombre) {
        for (Proyecto p : proyectosActivos()) {
            if (p.getNombre().equals(nombre)) return p;
        }
        return null;
    }

    public static List<Estudiante> estudiantesSinProyecto() {
        List<Estudiante> lista = new ArrayList<>();
        for (Estudiante e : estudiantes) {
            if (e.getProyectoId() == null && e.isActivo()) lista.add(e);
        }
        return lista;
    }

    public static List<Proyecto> proyectosQueBuscanApoyo(Aliado a) {
        List<Proyecto> lista = new ArrayList<>();
        for (Proyecto p : proyectos) {
            if (!p.isArchivado() && !a.apoya(p.getId())) lista.add(p);
        }
        return lista;
    }

    public static int contarEstudiantes(String estatus) {
        int n = 0;
        for (Estudiante e : estudiantes) {
            if (e.getEstatus().equals(estatus)) n++;
        }
        return n;
    }

    public static Mentor mentor(String nombre) {
        for (Mentor m : mentores) {
            if (m.getNombre().equals(nombre)) return m;
        }
        return null;
    }

    public static Estudiante estudiante(String matricula) {
        for (Estudiante e : estudiantes) {
            if (e.getMatricula().equals(matricula)) return e;
        }
        return null;
    }

    public static boolean mentorOcupado(String mentor, LocalDate fecha, String hora) {
        for (Mentoria m : mentorias) {
            if (m.getMentor().equals(mentor) && m.getFecha().equals(fecha) && m.getHora().equals(hora) && !m.isCancelada()) {
                return true;
            }
        }
        return false;
    }

    /* ---------- Altas ---------- */

    /** Los ids desde aquí son de registros nuevos (los de ejemplo usan ids menores). */
    private static final int ID_NUEVOS = 100;
    private static int sigProyecto = ID_NUEVOS;
    private static int sigAliado = ID_NUEVOS;
    private static int sigMentoria = 100;

    public static Proyecto agregarProyecto(String nombre, String descripcion, String ods, String saps, String comunidad,
                                           String municipio, int beneficiarios, LocalDate inicio, LocalDate fin,
                                           List<String> integrantes) {
        Proyecto p = new Proyecto(sigProyecto++, nombre, descripcion, ods, saps, comunidad, municipio, beneficiarios,
                inicio, fin, PALETA[proyectos.size() % PALETA.length], new ArrayList<>(), false, true);
        proyectos.add(p);
        for (int i = 0; i < integrantes.size(); i++) {
            Estudiante e = estudiante(integrantes.get(i));
            if (e != null) {
                e.setProyectoId(p.getId());
                e.setRol(i == 0 ? "Líder de equipo" : "Integrante");
            }
        }
        guardar();
        return p;
    }

    public static void agregarAliado(String nombre, String tipo, String correo, Integer proyecto) {
        List<Integer> ids = new ArrayList<>();
        if (proyecto != null) ids.add(proyecto);
        Aliado a = new Aliado(sigAliado++, nombre, tipo, correo, ids);
        aliados.add(a);
        cuentas.add(new Cuenta(correo, Rol.ALIADO, String.valueOf(a.getId())));
        guardar();
    }

    /** Alta de estudiante: crea su registro y su cuenta (sin contraseña hasta que la active). */
    public static void registrarEstudiante(Estudiante e) {
        estudiantes.add(e);
        cuentas.add(new Cuenta(e.getCorreo(), Rol.ALUMNO, e.getMatricula()));
        guardar();
    }

    public static void agendar(LocalDate fecha, String hora, String matricula, Mentor mentor) {
        agendar(fecha, hora, matricula, mentor, "");
    }

    public static void agendar(LocalDate fecha, String hora, String matricula, Mentor mentor, String nota) {
        Mentoria m = new Mentoria(sigMentoria++, fecha, hora, matricula, mentor.getNombre(), mentor.getTema(), nota);
        mentorias.add(m);
        ultimaMentoria = m;
    }

    /* ---------- Implementaciones (registro del alumno) ---------- */

    /** Implementaciones del proyecto, de la más nueva a la más antigua. */
    public static List<Implementacion> implementacionesDe(Proyecto p) {
        List<Implementacion> lista = new ArrayList<>();
        for (Implementacion i : implementaciones) {
            if (i.getProyectoId() == p.getId()) lista.add(i);
        }
        lista.sort(Comparator.comparing(Implementacion::getFecha).reversed());
        return lista;
    }

    /** Carpeta donde RegistrarImplementacionActivity guarda las fotos (JPG). */
    public static File carpetaFotos() {
        return Almacen.carpetaFotos();
    }

    /** Base de datos SQLite (la usa RegistrarImplementacionActivity para insertar). */
    public static BaseDatos baseDatos() {
        return Almacen.base();
    }

    /**
     * Agrega una implementación a la lista en memoria (después de guardarla en SQLite).
     * Si trae foto, también la suma a las evidencias del proyecto, para que el coordinador
     * y los aliados la vean en el detalle del proyecto.
     */
    public static void agregarImplementacion(Implementacion imp) {
        for (Implementacion i : implementaciones) {
            if (i.getId() == imp.getId()) return;
        }
        implementaciones.add(imp);
        Proyecto p = proyecto(imp.getProyectoId());
        if (p == null) return;
        if (imp.getFoto() != null) {
            Estudiante e = estudiante(imp.getMatricula());
            String autor = e != null ? e.getNombre().split(" ")[0] : imp.getMatricula();
            p.getEvidencias().add(new Evidencia(imp.getFoto(), imp.getTipo() + ": " + imp.getActividad(), autor, imp.getFecha()));
        }
    }

    /* ---------- Guardado en SQLite (BaseDatos.java) ---------- */

    /** Lo llama cada pantalla al abrir: abre la base de datos y carga lo guardado (solo la primera vez). */
    public static void iniciar(Context context) {
        if (Almacen.listo()) return;
        BaseDatos db = Almacen.abrir(context);
        try {
            cargar(db);
        } catch (Exception e) {
            Log.e("CIIS", "No se pudieron cargar los datos de SQLite", e);
        }
    }

    /**
     * Guarda en SQLite lo que registró la coordinación:
     * cuentas, proyectos nuevos, estudiantes nuevos (o de ejemplo asignados a un proyecto nuevo)
     * y aliados nuevos (o de ejemplo que apoyan un proyecto nuevo).
     */
    public static void guardar() {
        if (!Almacen.listo()) return;
        Set<String> registrados = new HashSet<>();
        for (Cuenta c : cuentas) {
            if (c.getRol() == Rol.ALUMNO) registrados.add(c.getRef());
        }
        for (Cuenta c : cuentas) Almacen.guardarCuenta(c);
        for (Proyecto p : proyectos) {
            if (p.getId() >= ID_NUEVOS) Almacen.guardarProyecto(p);
        }
        for (Estudiante e : estudiantes) {
            int pid = e.getProyectoId() != null ? e.getProyectoId() : 0;
            if (registrados.contains(e.getMatricula()) || pid >= ID_NUEVOS) Almacen.guardarEstudiante(e);
        }
        for (Aliado a : aliados) {
            boolean apoyaNuevo = false;
            for (Integer id : a.getProyectos()) {
                if (id >= ID_NUEVOS) apoyaNuevo = true;
            }
            if (a.getId() >= ID_NUEVOS || apoyaNuevo) Almacen.guardarAliado(a);
        }
    }

    /** Lee cada tabla con un Cursor y pasa las filas a las listas de la app. */
    private static void cargar(BaseDatos db) {
        // usuarios (alumnos y aliados; la coordinación se busca directo en la tabla al iniciar sesión)
        try (Cursor c = db.leerTodo("usuarios")) {
            while (c.moveToNext()) {
                String referencia = c.getString(c.getColumnIndexOrThrow("referencia"));
                Cuenta cuenta = new Cuenta(
                        c.getString(c.getColumnIndexOrThrow("correo")),
                        Rol.valueOf(c.getString(c.getColumnIndexOrThrow("rol"))),
                        referencia != null ? referencia : "",
                        Almacen.vacioANull(c.getString(c.getColumnIndexOrThrow("hash"))),
                        Almacen.vacioANull(c.getString(c.getColumnIndexOrThrow("sal"))));
                if (cuenta.getRol() != Rol.COORDINADOR && cuentaEnMemoria(cuenta.getCorreo()) == null) cuentas.add(cuenta);
            }
        }
        // proyectos
        try (Cursor c = db.leerTodo("proyectos")) {
            while (c.moveToNext()) {
                int id = c.getInt(c.getColumnIndexOrThrow("id"));
                if (proyecto(id) != null) continue;
                String fin = c.getString(c.getColumnIndexOrThrow("fin"));
                proyectos.add(new Proyecto(
                        id,
                        c.getString(c.getColumnIndexOrThrow("nombre")),
                        c.getString(c.getColumnIndexOrThrow("descripcion")),
                        c.getString(c.getColumnIndexOrThrow("ods")),
                        c.getString(c.getColumnIndexOrThrow("saps")),
                        c.getString(c.getColumnIndexOrThrow("comunidad")),
                        c.getString(c.getColumnIndexOrThrow("municipio")),
                        c.getInt(c.getColumnIndexOrThrow("beneficiarios")),
                        LocalDate.parse(c.getString(c.getColumnIndexOrThrow("inicio"))),
                        fin != null && !fin.isEmpty() ? LocalDate.parse(fin) : null,
                        c.getInt(c.getColumnIndexOrThrow("color")),
                        Almacen.objetivosDeJson(c.getString(c.getColumnIndexOrThrow("objetivos"))),
                        c.getInt(c.getColumnIndexOrThrow("archivado")) == 1,
                        c.getInt(c.getColumnIndexOrThrow("busca_apoyo")) == 1));
            }
        }
        // estudiantes: si ya existe (de ejemplo) solo se actualiza su proyecto; si no, se agrega
        try (Cursor c = db.leerTodo("estudiantes")) {
            while (c.moveToNext()) {
                String matricula = c.getString(c.getColumnIndexOrThrow("matricula"));
                int idProyecto = c.getInt(c.getColumnIndexOrThrow("proyecto_id"));
                Integer pid = idProyecto >= 0 && proyecto(idProyecto) != null ? idProyecto : null;
                String rolProyecto = c.getString(c.getColumnIndexOrThrow("rol"));
                if (rolProyecto == null) rolProyecto = "";
                Estudiante existente = estudiante(matricula);
                if (existente != null) {
                    existente.setProyectoId(pid);
                    existente.setRol(rolProyecto);
                } else {
                    estudiantes.add(new Estudiante(
                            matricula,
                            c.getString(c.getColumnIndexOrThrow("nombre")),
                            c.getString(c.getColumnIndexOrThrow("correo")),
                            c.getString(c.getColumnIndexOrThrow("programa")),
                            c.getInt(c.getColumnIndexOrThrow("generacion")),
                            c.getString(c.getColumnIndexOrThrow("frecuencia")),
                            c.getString(c.getColumnIndexOrThrow("estatus")),
                            pid, rolProyecto));
                }
            }
        }
        // aliados: si ya existe (de ejemplo) se le suman los proyectos; si no, se agrega
        try (Cursor c = db.leerTodo("aliados")) {
            while (c.moveToNext()) {
                int id = c.getInt(c.getColumnIndexOrThrow("id"));
                List<Integer> ids = new ArrayList<>();
                for (Integer pid : Almacen.enteros(c.getString(c.getColumnIndexOrThrow("proyectos")))) {
                    if (proyecto(pid) != null) ids.add(pid);
                }
                Aliado existente = null;
                for (Aliado a : aliados) {
                    if (a.getId() == id) existente = a;
                }
                if (existente != null) {
                    for (Integer pid : ids) {
                        if (!existente.apoya(pid)) existente.getProyectos().add(pid);
                    }
                } else {
                    aliados.add(new Aliado(id,
                            c.getString(c.getColumnIndexOrThrow("nombre")),
                            c.getString(c.getColumnIndexOrThrow("tipo")),
                            c.getString(c.getColumnIndexOrThrow("correo")),
                            ids));
                }
            }
        }
        // implementaciones (con su foto guardada como archivo JPG)
        try (Cursor c = db.leerTodo("implementaciones")) {
            while (c.moveToNext()) {
                String ruta = c.getString(c.getColumnIndexOrThrow("foto_ruta"));
                Bitmap foto = ruta != null ? BitmapFactory.decodeFile(ruta) : null;
                String comentario = c.getString(c.getColumnIndexOrThrow("comentario"));
                agregarImplementacion(new Implementacion(
                        c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getInt(c.getColumnIndexOrThrow("proyecto_id")),
                        c.getString(c.getColumnIndexOrThrow("matricula")),
                        c.getString(c.getColumnIndexOrThrow("tipo")),
                        c.getString(c.getColumnIndexOrThrow("actividad")),
                        c.getString(c.getColumnIndexOrThrow("lugar")),
                        LocalDate.parse(c.getString(c.getColumnIndexOrThrow("fecha"))),
                        c.getInt(c.getColumnIndexOrThrow("beneficiarios")),
                        comentario != null ? comentario : "",
                        foto));
            }
        }
        int maxProyecto = 0;
        for (Proyecto p : proyectos) maxProyecto = Math.max(maxProyecto, p.getId());
        int maxAliado = 0;
        for (Aliado a : aliados) maxAliado = Math.max(maxAliado, a.getId());
        sigProyecto = Math.max(sigProyecto, maxProyecto + 1);
        sigAliado = Math.max(sigAliado, maxAliado + 1);
    }

    /* ---------- Datos de ejemplo ---------- */

    /** Colores de los proyectos (ARGB). */
    private static final int[] PALETA = {
            0xFF6FBF73, 0xFF3B8FD9, 0xFFB05AB0, 0xFFF0A53A,
            0xFF3AA58C, 0xFF5B74CF, 0xFFE05A6D, 0xFFC9794A,
    };

    private static List<Objetivo> objetivos(List<String> nombres, int hechos) {
        List<Objetivo> lista = new ArrayList<>();
        for (int i = 0; i < nombres.size(); i++) lista.add(new Objetivo(nombres.get(i), i < hechos));
        return lista;
    }

    private static List<Objetivo> genericos(int total, int hechos) {
        List<String> nombres = new ArrayList<>();
        for (int i = 1; i <= total; i++) nombres.add("Objetivo " + i);
        return objetivos(nombres, hechos);
    }

    static {
        for (int i = 1; i <= 17; i++) ods.add("ODS " + i);

        LocalDate h = LocalDate.now();

        proyectos.add(new Proyecto(
                1, "Huertos comunitarios", "Huertos de traspatio con familias de la comunidad",
                "ODS 2 · Hambre cero", "Gestión de impacto social", "San Andrés Cholula", "San Andrés Cholula",
                40, LocalDate.of(2026, 2, 15), LocalDate.of(2026, 12, 15), PALETA[0],
                objetivos(Arrays.asList(
                        "Diagnóstico con 10 familias", "Taller de composta", "Preparar camas de cultivo",
                        "Siembra de hortalizas", "Sistema de riego por goteo", "Primera cosecha",
                        "Recetario con lo cosechado", "Entrega de huertos a las familias"), 5),
                false, false));
        proyectos.add(new Proyecto(
                2, "Agua limpia para todos", "Filtros caseros de agua para escuelas rurales",
                "ODS 6 · Agua limpia", "Salud comunitaria y bienestar", "Santa María Tonantzintla", "San Andrés Cholula",
                120, LocalDate.of(2026, 3, 1), LocalDate.of(2027, 1, 30), PALETA[1], genericos(11, 5), false, false));
        proyectos.add(new Proyecto(
                3, "Robótica para niñas", "Talleres de robótica para primarias públicas",
                "ODS 5 · Igualdad de género", "Innovación educativa comunitaria", "Centro", "Puebla",
                60, LocalDate.of(2026, 1, 20), LocalDate.of(2026, 12, 10), PALETA[5], genericos(5, 4), false, false));
        proyectos.add(new Proyecto(
                4, "Energía solar comunitaria", "Paneles solares para el centro comunitario",
                "ODS 7 · Energía asequible", "Trabajo y competitividad sostenible", "San Miguel Canoa", "Puebla",
                200, LocalDate.of(2026, 5, 4), LocalDate.of(2027, 5, 4), PALETA[3], genericos(5, 1), false, false));
        proyectos.add(new Proyecto(
                5, "Reciclaje escolar", "Separación de residuos en secundarias",
                "ODS 12 · Producción responsable", "Desarrollo humano y social", "Amalucan", "Puebla",
                300, LocalDate.of(2026, 4, 10), LocalDate.of(2026, 12, 20), PALETA[4], genericos(20, 7), false, false));
        proyectos.add(new Proyecto(
                6, "Puentes digitales", "Alfabetización digital para adultos mayores",
                "ODS 4 · Educación de calidad", "Innovación educativa comunitaria", "La Paz", "Puebla",
                35, LocalDate.of(2026, 11, 3), null, PALETA[2], genericos(6, 0), false, true));
        proyectos.add(new Proyecto(
                7, "Escuela verde", "Azoteas verdes en escuelas",
                "ODS 11 · Ciudades sostenibles", "Gestión de impacto social", "Xonacatepec", "Puebla",
                90, LocalDate.of(2025, 8, 18), LocalDate.of(2026, 6, 30), PALETA[6], genericos(4, 2), true, false));

        estudiantes.add(new Estudiante("A0375", "Ana López Pérez", "alumno01@gmail.com", "BL-UAF", 2024, "Quincenal", "Activo", 1, "Líder de equipo"));
        estudiantes.add(new Estudiante("A0412", "Carlos Ramírez Soto", "carlos.ramirez@upaep.mx", "BL", 2024, "Quincenal", "Activo", 1, "Integrante"));
        estudiantes.add(new Estudiante("A0418", "Sofía Torres Medina", "sofia.torres@upaep.mx", "Beca Liderazgo", 2025, "Quincenal", "Activo", 1, "Integrante"));
        estudiantes.add(new Estudiante("A0433", "Diego Hernández Ruiz", "diego.hernandez@upaep.mx", "Voluntario", 2023, "Mensual", "Activo", 1, "Becario"));
        estudiantes.add(new Estudiante("A0441", "Valeria Cruz Lima", "valeria.cruz@upaep.mx", "Voluntaria", 2025, "Quincenal", "Activo", 1, "Voluntario"));
        estudiantes.add(new Estudiante("A0502", "Mariana Flores Gil", "mariana.flores@upaep.mx", "Beca Liderazgo", 2023, "Semanal", "Activo", 2, "Líder de equipo"));
        estudiantes.add(new Estudiante("A0510", "Jorge Vega Paz", "jorge.vega@upaep.mx", "UAF", 2024, "Semanal", "Activo", 2, "Integrante"));
        estudiantes.add(new Estudiante("A0521", "Isabel Rojas Peña", "alumno02@gmail.com", "BL-UAF", 2025, "Quincenal", "Activo", 3, "Líder de equipo"));
        estudiantes.add(new Estudiante("A0533", "Lucía Luna Ortiz", "lucia.luna@upaep.mx", "Voluntarios", 2024, "Quincenal", "Activo", 3, "Integrante"));
        estudiantes.add(new Estudiante("A0540", "Raúl Pineda Cano", "raul.pineda@upaep.mx", "BL-UAF", 2023, "Mensual", "En pausa", 4, "Líder de equipo"));
        estudiantes.add(new Estudiante("A0555", "Gabriela Ruiz Mora", "gabriela.ruiz@upaep.mx", "BL", 2024, "Quincenal", "Activo", 5, "Líder de equipo"));
        estudiantes.add(new Estudiante("A0560", "Tomás Aguilar León", "tomas.aguilar@upaep.mx", "Voluntario", 2022, "Mensual", "Baja", null, ""));
        estudiantes.add(new Estudiante("A0571", "Paula Méndez Ríos", "paula.mendez@upaep.mx", "Voluntaria", 2025, "Quincenal"));
        estudiantes.add(new Estudiante("A0578", "Luis Ortega Vela", "luis.ortega@upaep.mx", "UAF", 2025, "Semanal"));
        estudiantes.add(new Estudiante("A0584", "Fernanda Salas Rey", "fernanda.salas@upaep.mx", "Beca Liderazgo", 2025, "Quincenal"));

        List<Integer> del1al10 = new ArrayList<>();
        for (int i = 1; i <= 10; i++) del1al10.add(i);
        aliados.add(new Aliado(1, "Fundación Bepensa", "Fundación", "aliado01@gmail.com", Arrays.asList(1, 3)));
        aliados.add(new Aliado(2, "Ayuntamiento de Puebla", "Gobierno", "contacto@pueblacapital.gob.mx", Arrays.asList(1, 2, 4)));
        aliados.add(new Aliado(3, "Empresa Solar MX", "Empresa", "hola@solarmx.com", Collections.singletonList(4)));
        aliados.add(new Aliado(4, "Red Educativa Puebla", "OSC", "red@educapuebla.org", del1al10));

        mentores.add(new Mentor("Dr. Luis Canché", "Modelo de negocio", "luis.canche@upaep.mx"));
        mentores.add(new Mentor("Mtra. Paola Ríos", "Medición de impacto", "paola.rios@upaep.mx"));
        mentores.add(new Mentor("Ing. Jorge Sosa", "Prototipado", "jorge.sosa@upaep.mx"));
        mentores.add(new Mentor("Lic. Marta Díaz", "Comunicación y redes", "marta.diaz@upaep.mx"));

        List<Mentor> m = mentores;
        mentorias.add(new Mentoria(1, h.plusDays(2), "10:00", "A0375", m.get(0).getNombre(), m.get(0).getTema()));
        mentorias.add(new Mentoria(2, h.plusDays(16), "12:00", "A0375", m.get(1).getNombre(), m.get(1).getTema()));
        mentorias.add(new Mentoria(3, h.minusDays(12), "10:00", "A0375", m.get(2).getNombre(), m.get(2).getTema()));
        mentorias.add(new Mentoria(4, h.minusDays(26), "16:00", "A0375", m.get(0).getNombre(), m.get(0).getTema()));
        mentorias.add(new Mentoria(5, h.minusDays(40), "11:00", "A0375", m.get(3).getNombre(), m.get(3).getTema()));
        mentorias.add(new Mentoria(6, h.plusDays(1), "09:00", "A0502", m.get(1).getNombre(), m.get(1).getTema()));
        mentorias.add(new Mentoria(7, h.plusDays(3), "17:00", "A0521", m.get(2).getNombre(), m.get(2).getTema()));
    }
}
