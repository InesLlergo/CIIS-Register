package mx.upaep.ciisregistry.data;

import android.graphics.Bitmap;

import java.time.LocalDate;

/**
 * Registro de implementación: una actividad que el equipo hizo en la comunidad
 * (taller, visita, entrega…) con su foto de evidencia.
 * Se captura en RegistrarImplementacionActivity y se muestra en el perfil, Progreso y el detalle del proyecto.
 */
public class Implementacion {
    private final int id;
    private final int proyectoId;
    private final String matricula;
    private final String tipo;
    private final String actividad;
    private final String lugar;
    private final LocalDate fecha;
    private final int beneficiarios;
    private final String comentario;
    private final Bitmap foto;

    public Implementacion(int id, int proyectoId, String matricula, String tipo, String actividad, String lugar,
                          LocalDate fecha, int beneficiarios, String comentario, Bitmap foto) {
        this.id = id;
        this.proyectoId = proyectoId;
        this.matricula = matricula;
        this.tipo = tipo;
        this.actividad = actividad;
        this.lugar = lugar;
        this.fecha = fecha;
        this.beneficiarios = beneficiarios;
        this.comentario = comentario;
        this.foto = foto;
    }

    public int getId() {
        return id;
    }

    public int getProyectoId() {
        return proyectoId;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getTipo() {
        return tipo;
    }

    public String getActividad() {
        return actividad;
    }

    public String getLugar() {
        return lugar;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public int getBeneficiarios() {
        return beneficiarios;
    }

    public String getComentario() {
        return comentario;
    }

    public Bitmap getFoto() {
        return foto;
    }
}
