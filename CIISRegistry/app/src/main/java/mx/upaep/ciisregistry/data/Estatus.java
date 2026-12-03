package mx.upaep.ciisregistry.data;

/** Estatus de un proyecto, con el texto que se muestra en pantalla. */
public enum Estatus {
    NO_INICIADO("No iniciado"),
    EN_PROGRESO("En progreso"),
    TERMINADO("Terminado"),
    ARCHIVADO("Archivado");

    private final String texto;

    Estatus(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }
}
