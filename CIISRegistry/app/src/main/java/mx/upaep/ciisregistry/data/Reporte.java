package mx.upaep.ciisregistry.data;

import java.util.List;
import java.util.function.Supplier;

/** Un reporte descargable: una tabla (filas y columnas) que se guarda como CSV y se abre en Excel. */
public class Reporte {
    private final String clave;
    private final String titulo;
    private final String descripcion;
    private final Supplier<List<List<String>>> filas;

    public Reporte(String clave, String titulo, String descripcion, Supplier<List<List<String>>> filas) {
        this.clave = clave;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.filas = filas;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /** Calcula las filas con los datos de este momento (la primera fila son los encabezados). */
    public List<List<String>> filas() {
        return filas.get();
    }

    /** Nombre del archivo, por ejemplo reporte_proyectos_20261127.csv */
    public String archivo() {
        return "reporte_" + clave + "_" + Repo.hoy().toString().replace("-", "") + ".csv";
    }
}
