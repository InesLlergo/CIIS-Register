package mx.upaep.ciisregistry.data;

import android.graphics.Bitmap;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Un proyecto de innovación social con sus objetivos y evidencias. */
public class Proyecto {
    private final int id;
    private final String nombre;
    private final String descripcion;
    private final String ods;
    private final String saps;
    private final String comunidad;
    private final String municipio;
    private final int beneficiarios;
    private final LocalDate inicio;
    private final LocalDate fin;          // null = sin fecha de fin
    private final int color;              // color ARGB del proyecto
    private final boolean buscaApoyo;
    private boolean archivado;

    private final List<Objetivo> objetivos = new ArrayList<>();
    private final List<Evidencia> evidencias = new ArrayList<>();

    public Proyecto(int id, String nombre, String descripcion, String ods, String saps, String comunidad,
                    String municipio, int beneficiarios, LocalDate inicio, LocalDate fin, int color,
                    List<Objetivo> objetivos, boolean archivado, boolean buscaApoyo) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.ods = ods;
        this.saps = saps;
        this.comunidad = comunidad;
        this.municipio = municipio;
        this.beneficiarios = beneficiarios;
        this.inicio = inicio;
        this.fin = fin;
        this.color = color;
        this.objetivos.addAll(objetivos);
        this.archivado = archivado;
        this.buscaApoyo = buscaApoyo;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getOds() {
        return ods;
    }

    public String getSaps() {
        return saps;
    }

    public String getComunidad() {
        return comunidad;
    }

    public String getMunicipio() {
        return municipio;
    }

    public int getBeneficiarios() {
        return beneficiarios;
    }

    public LocalDate getInicio() {
        return inicio;
    }

    public LocalDate getFin() {
        return fin;
    }

    public int getColor() {
        return color;
    }

    public boolean isBuscaApoyo() {
        return buscaApoyo;
    }

    public boolean isArchivado() {
        return archivado;
    }

    public void setArchivado(boolean archivado) {
        this.archivado = archivado;
    }

    public List<Objetivo> getObjetivos() {
        return objetivos;
    }

    public List<Evidencia> getEvidencias() {
        return evidencias;
    }

    /** Foto del proyecto: la evidencia más reciente con foto (igual que imagen_proyecto() del sitio web). */
    public Bitmap getFotoProyecto() {
        for (int i = evidencias.size() - 1; i >= 0; i--) {
            Bitmap foto = evidencias.get(i).getFoto();
            if (foto != null) return foto;
        }
        return null;
    }

    /** Cuántos objetivos están cumplidos. */
    public int getHechos() {
        int n = 0;
        for (Objetivo o : objetivos) {
            if (o.isCumplido()) n++;
        }
        return n;
    }

    /** Regla del Figma: No iniciado 0 %, En progreso según objetivos, Archivado 0 %, Terminado 100 %. */
    public Estatus getEstatus() {
        int hechos = getHechos();
        if (archivado) return Estatus.ARCHIVADO;
        if (objetivos.isEmpty() || hechos == 0) return Estatus.NO_INICIADO;
        if (hechos == objetivos.size()) return Estatus.TERMINADO;
        return Estatus.EN_PROGRESO;
    }

    /** Porcentaje de avance (0 a 100). */
    public int getAvance() {
        switch (getEstatus()) {
            case TERMINADO:
                return 100;
            case EN_PROGRESO:
                return getHechos() * 100 / objetivos.size();
            default:
                return 0; // ARCHIVADO y NO_INICIADO
        }
    }

    /** Ej. "15 feb 2026 – 15 dic 2026". */
    public String getPeriodo() {
        String finTexto = fin != null ? Fechas.corta(fin) : "sin fecha de fin";
        return Fechas.corta(inicio) + " – " + finTexto;
    }
}
