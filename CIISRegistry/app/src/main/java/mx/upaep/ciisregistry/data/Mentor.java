package mx.upaep.ciisregistry.data;

/** Mentor y el tema en el que asesora. */
public class Mentor {
    private final String nombre;
    private final String tema;
    private final String correo;

    public Mentor(String nombre, String tema) {
        this(nombre, tema, "");
    }

    public Mentor(String nombre, String tema, String correo) {
        this.nombre = nombre;
        this.tema = tema;
        this.correo = correo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTema() {
        return tema;
    }

    public String getCorreo() {
        return correo;
    }
}
