package mx.upaep.ciisregistry.data;

/**
 * Una cuenta de acceso. "ref" es la matrícula (alumno) o el id del aliado.
 * La contraseña nunca se guarda tal cual: solo su hash PBKDF2 y la sal.
 */
public class Cuenta {
    private final String correo;
    private final Rol rol;
    private final String ref;
    private String hash;   // null mientras no active su cuenta
    private String sal;

    public Cuenta(String correo, Rol rol, String ref) {
        this(correo, rol, ref, null, null);
    }

    public Cuenta(String correo, Rol rol, String ref, String hash, String sal) {
        this.correo = correo;
        this.rol = rol;
        this.ref = ref;
        this.hash = hash;
        this.sal = sal;
    }

    public String getCorreo() {
        return correo;
    }

    public Rol getRol() {
        return rol;
    }

    public String getRef() {
        return ref;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public String getSal() {
        return sal;
    }

    public void setSal(String sal) {
        this.sal = sal;
    }

    /** Ya creó su contraseña. */
    public boolean isActiva() {
        return hash != null;
    }
}
