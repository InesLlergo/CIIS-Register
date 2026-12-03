package mx.upaep.ciisregistry.data;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.CalendarContract;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

/** Acciones que usan otras apps del teléfono: Calendario, Descargas y Compartir. */
public final class Sistema {

    /** Dirección (Uri) del último reporte guardado, para poder compartirlo. */
    private static Uri ultimoReporte = null;

    private Sistema() {
    }

    /** Intent implícito: abre la app de Calendario con la mentoría lista para guardar e invita al mentor por correo. */
    public static boolean abrirEnCalendario(Context context, Mentoria m) {
        long inicio = m.getFecha().atTime(LocalTime.parse(m.getHora()))
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        Estudiante alumno = Repo.estudiante(m.getMatricula());
        Mentor mentor = Repo.mentor(m.getMentor());

        StringBuilder correos = new StringBuilder();
        if (mentor != null && !mentor.getCorreo().trim().isEmpty()) correos.append(mentor.getCorreo());
        if (alumno != null) {
            if (correos.length() > 0) correos.append(",");
            correos.append(alumno.getCorreo());
        }
        String descripcion = ("Mentor: " + m.getMentor() + "\nEstudiante: "
                + (alumno != null ? alumno.getNombre() : m.getMatricula()) + "\n" + m.getNota()).trim();

        Intent intent = new Intent(Intent.ACTION_INSERT);
        intent.setData(CalendarContract.Events.CONTENT_URI);
        intent.putExtra(CalendarContract.Events.TITLE, "Mentoría CIIS · " + m.getTema());
        intent.putExtra(CalendarContract.Events.DESCRIPTION, descripcion);
        intent.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, inicio);
        intent.putExtra(CalendarContract.EXTRA_EVENT_END_TIME, inicio + 60 * 60 * 1000);
        intent.putExtra(Intent.EXTRA_EMAIL, correos.toString());
        try {
            context.startActivity(intent);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Guarda el reporte como CSV (se abre en Excel) en la carpeta Descargas.
     * Regresa el nombre del archivo o null si falló.
     */
    public static String guardarReporteCsv(Context context, String nombre, List<List<String>> filas) {
        StringBuilder texto = new StringBuilder("﻿"); // BOM: Excel reconoce los acentos
        for (int i = 0; i < filas.size(); i++) {
            if (i > 0) texto.append("\r\n");
            List<String> fila = filas.get(i);
            for (int j = 0; j < fila.size(); j++) {
                if (j > 0) texto.append(",");
                texto.append("\"").append(fila.get(j).replace("\"", "\"\"")).append("\"");
            }
        }
        byte[] bytes = texto.toString().getBytes(StandardCharsets.UTF_8);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues valores = new ContentValues();
                valores.put(MediaStore.MediaColumns.DISPLAY_NAME, nombre);
                valores.put(MediaStore.MediaColumns.MIME_TYPE, "text/csv");
                valores.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores);
                if (uri == null) return null;
                try (OutputStream salida = context.getContentResolver().openOutputStream(uri)) {
                    if (salida == null) return null;
                    salida.write(bytes);
                }
                ultimoReporte = uri;
            } else {
                ultimoReporte = null;
                // Android 8–9: carpeta Descargas propia de la app (no pide permisos)
                File dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                if (dir == null) dir = context.getFilesDir();
                try (FileOutputStream salida = new FileOutputStream(new File(dir, nombre))) {
                    salida.write(bytes);
                }
            }
            return nombre;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Intent implícito: abre la ventana de "Compartir" de Android (correo, WhatsApp, Drive…)
     * con el archivo del reporte. Regresa false si no se puede.
     */
    public static boolean compartirReporte(Context context) {
        if (ultimoReporte == null) return false;
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_STREAM, ultimoReporte);
        intent.putExtra(Intent.EXTRA_SUBJECT, "Reporte CIIS Registry");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            context.startActivity(Intent.createChooser(intent, "Compartir reporte"));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
