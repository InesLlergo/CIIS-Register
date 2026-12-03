package mx.upaep.ciisregistry.data;

/** Un objetivo del proyecto; el alumno lo marca como cumplido. */
public class Objetivo {
    private final String texto;
    private boolean cumplido;

    public Objetivo(String texto, boolean cumplido) {
        this.texto = texto;
        this.cumplido = cumplido;
    }

    public String getTexto() {
        return texto;
    }

    public boolean isCumplido() {
        return cumplido;
    }

    public void setCumplido(boolean cumplido) {
        this.cumplido = cumplido;
    }
}
