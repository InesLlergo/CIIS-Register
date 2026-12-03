package mx.upaep.ciisregistry.data;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Puente entre Repo y la base SQLite (BaseDatos.java).
 * Aquí se convierten los objetos de la app en filas de las tablas y al revés.
 * (Solo se usa dentro del paquete data.)
 */
final class Almacen {
    private static BaseDatos db;

    /** Carpeta privada de la app, donde se guardan las fotos de las implementaciones. */
    private static File carpetaFotos;

    private Almacen() {
    }

    static boolean listo() {
        return db != null;
    }

    static BaseDatos abrir(Context context) {
        BaseDatos base = new BaseDatos(context.getApplicationContext());
        db = base;
        carpetaFotos = context.getApplicationContext().getFilesDir();
        return base;
    }

    static BaseDatos base() {
        return db;
    }

    static File carpetaFotos() {
        return carpetaFotos;
    }

    /* ---------- Cuenta <-> fila de "usuarios" ---------- */

    /** Columnas: correo, rol, referencia, hash, sal. */
    static Cuenta cuentaDeFila(String[] f) {
        return new Cuenta(
                f[0] != null ? f[0] : "",
                Rol.valueOf(f[1] != null ? f[1] : "ALUMNO"),
                f[2] != null ? f[2] : "",
                vacioANull(f[3]),
                vacioANull(f[4]));
    }

    static void guardarCuenta(Cuenta c) {
        if (db == null) return;
        db.guardarUsuario(c.getCorreo(), c.getRol().name(), c.getRef(),
                c.getHash() != null ? c.getHash() : "",
                c.getSal() != null ? c.getSal() : "");
    }

    /* ---------- Objetivos <-> texto (columna "objetivos") ---------- */

    static String objetivosAJson(Proyecto p) {
        JSONArray a = new JSONArray();
        try {
            for (Objetivo o : p.getObjetivos()) {
                a.put(new JSONObject().put("t", o.getTexto()).put("c", o.isCumplido()));
            }
        } catch (JSONException e) {
            // No pasa con texto y booleanos
        }
        return a.toString();
    }

    static List<Objetivo> objetivosDeJson(String texto) {
        List<Objetivo> lista = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(texto != null ? texto : "[]");
            for (int i = 0; i < a.length(); i++) {
                JSONObject j = a.getJSONObject(i);
                lista.add(new Objetivo(j.getString("t"), j.getBoolean("c")));
            }
        } catch (JSONException e) {
            // Texto dañado: el proyecto queda sin objetivos
        }
        return lista;
    }

    /* ---------- Guardar filas ---------- */

    static void guardarProyecto(Proyecto p) {
        if (db == null) return;
        db.guardarProyecto(
                p.getId(), p.getNombre(), p.getDescripcion(), p.getOds(), p.getSaps(), p.getComunidad(),
                p.getMunicipio(), p.getBeneficiarios(), p.getInicio().toString(),
                p.getFin() != null ? p.getFin().toString() : "", p.getColor(),
                p.isArchivado(), p.isBuscaApoyo(), objetivosAJson(p));
    }

    static void guardarEstudiante(Estudiante e) {
        if (db == null) return;
        db.guardarEstudiante(
                e.getMatricula(), e.getNombre(), e.getCorreo(), e.getPrograma(), e.getGeneracion(),
                e.getFrecuencia(), e.getEstatus(), e.getProyectoId() != null ? e.getProyectoId() : -1, e.getRol());
    }

    static void guardarAliado(Aliado a) {
        if (db == null) return;
        StringBuilder ids = new StringBuilder();
        for (Integer id : a.getProyectos()) {
            if (ids.length() > 0) ids.append(",");
            ids.append(id);
        }
        db.guardarAliado(a.getId(), a.getNombre(), a.getTipo(), a.getCorreo(), ids.toString());
    }

    /** "1,3,100" -> [1, 3, 100] */
    static List<Integer> enteros(String texto) {
        List<Integer> lista = new ArrayList<>();
        if (texto == null) return lista;
        for (String parte : texto.split(",")) {
            try {
                lista.add(Integer.parseInt(parte.trim()));
            } catch (NumberFormatException e) {
                // se ignora
            }
        }
        return lista;
    }

    static String vacioANull(String s) {
        return s == null || s.isEmpty() ? null : s;
    }
}
