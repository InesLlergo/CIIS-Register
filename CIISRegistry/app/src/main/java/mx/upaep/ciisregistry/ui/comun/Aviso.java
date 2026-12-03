package mx.upaep.ciisregistry.ui.comun;

/** Mensaje de error o de éxito que se muestra en una ventanita (pantallas de error del Figma). */
public class Aviso {
    public final String titulo;
    public final String mensaje;
    public final boolean exito;

    public Aviso(String titulo, String mensaje) {
        this(titulo, mensaje, false);
    }

    public Aviso(String titulo, String mensaje, boolean exito) {
        this.titulo = titulo;
        this.mensaje = mensaje;
        this.exito = exito;
    }
}
