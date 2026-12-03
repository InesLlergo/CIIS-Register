package mx.upaep.ciisregistry.data;

/** Persona de la coordinación del CIIS (acompaña a los estudiantes). */
public class Coordinador {
    private final String nombre;
    private final String puesto;
    private final String area;
    private final String correo;

    public Coordinador(String nombre, String puesto, String area, String correo) {
        this.nombre = nombre;
        this.puesto = puesto;
        this.area = area;
        this.correo = correo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPuesto() {
        return puesto;
    }

    public String getArea() {
        return area;
    }

    public String getCorreo() {
        return correo;
    }
}
