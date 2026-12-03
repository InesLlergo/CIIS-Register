package mx.upaep.ciisregistry.data;

import android.graphics.Bitmap;

import java.time.LocalDate;

/** Foto de avance que sube el equipo, con su comentario. */
public class Evidencia {
    private final Bitmap foto;
    private final String comentario;
    private final String autor;
    private final LocalDate fecha;

    public Evidencia(Bitmap foto, String comentario, String autor, LocalDate fecha) {
        this.foto = foto;
        this.comentario = comentario;
        this.autor = autor;
        this.fecha = fecha;
    }

    public Bitmap getFoto() {
        return foto;
    }

    public String getComentario() {
        return comentario;
    }

    public String getAutor() {
        return autor;
    }

    public LocalDate getFecha() {
        return fecha;
    }
}
