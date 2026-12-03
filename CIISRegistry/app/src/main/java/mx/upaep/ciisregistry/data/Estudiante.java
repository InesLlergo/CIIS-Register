package mx.upaep.ciisregistry.data;

import android.graphics.Bitmap;

/** Alumno registrado por la coordinación. */
public class Estudiante {
    private final String matricula;
    private final String nombre;
    private final String correo;
    private final String programa;
    private final int generacion;
    private final String frecuencia;
    private String estatus;
    private Integer proyectoId;   // null = sin proyecto
    private String rol;           // rol dentro del proyecto
    private Bitmap foto;          // foto de perfil

    /** Estudiante activo y sin proyecto. */
    public Estudiante(String matricula, String nombre, String correo, String programa, int generacion, String frecuencia) {
        this(matricula, nombre, correo, programa, generacion, frecuencia, "Activo", null, "");
    }

    public Estudiante(String matricula, String nombre, String correo, String programa, int generacion,
                      String frecuencia, String estatus, Integer proyectoId, String rol) {
        this.matricula = matricula;
        this.nombre = nombre;
        this.correo = correo;
        this.programa = programa;
        this.generacion = generacion;
        this.frecuencia = frecuencia;
        this.estatus = estatus;
        this.proyectoId = proyectoId;
        this.rol = rol;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getPrograma() {
        return programa;
    }

    public int getGeneracion() {
        return generacion;
    }

    public String getFrecuencia() {
        return frecuencia;
    }

    public String getEstatus() {
        return estatus;
    }

    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    public Integer getProyectoId() {
        return proyectoId;
    }

    public void setProyectoId(Integer proyectoId) {
        this.proyectoId = proyectoId;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public Bitmap getFoto() {
        return foto;
    }

    public void setFoto(Bitmap foto) {
        this.foto = foto;
    }

    public boolean isActivo() {
        return "Activo".equals(estatus);
    }
}
