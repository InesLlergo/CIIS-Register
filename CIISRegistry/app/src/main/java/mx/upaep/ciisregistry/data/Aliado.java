package mx.upaep.ciisregistry.data;

import java.util.ArrayList;
import java.util.List;

/** Organización que apoya proyectos (empresa, fundación, gobierno…). */
public class Aliado {
    private final int id;
    private final String nombre;
    private final String tipo;
    private final String correo;
    private final List<Integer> proyectos = new ArrayList<>(); // ids de los proyectos que apoya

    public Aliado(int id, String nombre, String tipo, String correo, List<Integer> proyectos) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.correo = correo;
        this.proyectos.addAll(proyectos);
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public String getCorreo() {
        return correo;
    }

    public List<Integer> getProyectos() {
        return proyectos;
    }

    /** ¿Apoya el proyecto con ese id? */
    public boolean apoya(int proyectoId) {
        return proyectos.contains(proyectoId);
    }
}
