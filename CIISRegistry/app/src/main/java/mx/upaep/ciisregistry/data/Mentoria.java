package mx.upaep.ciisregistry.data;

import java.time.LocalDate;

/** Asesoría de un mentor con un estudiante. */
public class Mentoria {
    private final int id;
    private final LocalDate fecha;
    private final String hora;
    private final String matricula;
    private final String mentor;
    private final String tema;
    private final String nota;
    private boolean cancelada = false;

    public Mentoria(int id, LocalDate fecha, String hora, String matricula, String mentor, String tema) {
        this(id, fecha, hora, matricula, mentor, tema, "");
    }

    public Mentoria(int id, LocalDate fecha, String hora, String matricula, String mentor, String tema, String nota) {
        this.id = id;
        this.fecha = fecha;
        this.hora = hora;
        this.matricula = matricula;
        this.mentor = mentor;
        this.tema = tema;
        this.nota = nota;
    }

    public int getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getHora() {
        return hora;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getMentor() {
        return mentor;
    }

    public String getTema() {
        return tema;
    }

    public String getNota() {
        return nota;
    }

    public boolean isCancelada() {
        return cancelada;
    }

    public void setCancelada(boolean cancelada) {
        this.cancelada = cancelada;
    }
}
