package mx.upaep.ciisregistry.ui.comun;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Aliado;
import mx.upaep.ciisregistry.data.Estudiante;
import mx.upaep.ciisregistry.data.Evidencia;
import mx.upaep.ciisregistry.data.Fechas;
import mx.upaep.ciisregistry.data.Implementacion;
import mx.upaep.ciisregistry.data.Mentoria;
import mx.upaep.ciisregistry.data.Objetivo;
import mx.upaep.ciisregistry.data.Proyecto;
import mx.upaep.ciisregistry.data.Repo;

/** Partes del detalle de un proyecto que usan alumno, aliado y coordinador (antes Comun.kt). */
public final class SeccionesProyecto {

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private SeccionesProyecto() {
    }

    /** DetalleProyecto/claro y DetalleProyectoAliado/claro (mismo contenido). */
    public static void detalle(Context c, LinearLayout col, Proyecto p, String volver, Runnable onVolver) {
        col.addView(Ui.encabezado(c, p.getNombre(), p.getDescripcion(), volver, onVolver));

        // Foto del proyecto (como en el sitio web): la evidencia más reciente o el color del proyecto
        CajaProporcion foto = new CajaProporcion(c, 16f / 9f);
        foto.setBackground(Ui.redondo(p.getColor(), Ui.dp(c, 16)));
        foto.setClipToOutline(true);
        if (p.getFotoProyecto() != null) {
            foto.addView(Ui.imagen(c, p.getFotoProyecto()), new FrameLayout.LayoutParams(MATCH, MATCH));
        } else {
            TextView t = Ui.texto(c, "Aún sin foto del proyecto", 16, Color.WHITE, Ui.MEDIA);
            foto.addView(t, new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER));
        }
        col.addView(foto);

        col.addView(tarjetaAvance(c, p));

        LinearLayout datos = Ui.tarjeta(c);
        datos.addView(Ui.tituloSeccion(c, "Datos del proyecto"));
        datos.addView(Ui.filaDato(c, "ODS", p.getOds()));
        datos.addView(Ui.filaDato(c, "Clasificación SAPS", p.getSaps()));
        datos.addView(Ui.filaDato(c, "Estatus", p.getEstatus().getTexto()));
        col.addView(datos);

        col.addView(tarjetaImplementacion(c, p));

        LinearLayout participantes = Ui.tarjeta(c);
        participantes.addView(Ui.tituloSeccion(c, "Participantes"));
        List<Estudiante> integ = Repo.integrantes(p);
        if (integ.isEmpty()) participantes.addView(Ui.textoSuave(c, "Sin integrantes todavía."));
        for (Estudiante e : integ) {
            participantes.addView(Ui.itemLista(c, e.getNombre(), e.getRol() + " · " + e.getMatricula(),
                    R.drawable.ic_persona, Colores.ROJO, null, null));
        }
        col.addView(participantes);

        LinearLayout aliados = Ui.tarjeta(c);
        aliados.addView(Ui.tituloSeccion(c, "Aliados"));
        List<Aliado> al = Repo.aliadosDe(p);
        if (al.isEmpty()) aliados.addView(Ui.textoSuave(c, "Este proyecto aún no tiene aliados."));
        for (Aliado a : al) {
            aliados.addView(Ui.itemLista(c, a.getNombre(), "Tipo de aliado: " + a.getTipo(),
                    R.drawable.ic_grupo, Colores.AZUL, null, null));
        }
        col.addView(aliados);

        LinearLayout mentorias = Ui.tarjeta(c);
        mentorias.addView(Ui.tituloSeccion(c, "Mentorías"));
        List<Mentoria> ms = Repo.mentoriasDeProyecto(p);
        if (ms.isEmpty()) mentorias.addView(Ui.textoSuave(c, "Sin mentorías registradas."));
        for (Mentoria m : ms) {
            mentorias.addView(Ui.itemLista(c, Fechas.larga(m.getFecha()) + " · " + m.getHora(),
                    m.getMentor() + " · " + m.getTema(), R.drawable.ic_evento, Colores.AMBAR, null, null));
        }
        col.addView(mentorias);

        LinearLayout imps = Ui.tarjeta(c);
        imps.addView(Ui.tituloSeccion(c, "Implementaciones registradas"));
        List<Implementacion> lista = Repo.implementacionesDe(p);
        if (lista.isEmpty()) imps.addView(Ui.textoSuave(c, "El equipo aún no registra implementaciones."));
        else listaImplementaciones(c, imps, lista);
        col.addView(imps);

        if (!p.getEvidencias().isEmpty()) {
            LinearLayout ev = Ui.tarjeta(c);
            ev.addView(Ui.tituloSeccion(c, "Evidencias"));
            galeriaEvidencias(c, ev, p.getEvidencias());
            col.addView(ev);
        }
    }

    public static LinearLayout tarjetaAvance(Context c, Proyecto p) {
        LinearLayout t = Ui.tarjeta(c);
        LinearLayout arriba = Ui.fila(c, 8);
        arriba.addView(Ui.tituloSeccion(c, "Avance"), Ui.peso(1));
        arriba.addView(Ui.chipEstatus(c, p.getEstatus()));
        t.addView(arriba);
        t.addView(Ui.texto(c, p.getAvance() + "%", 30, Colores.ROJO, Ui.GRUESA));
        t.addView(Ui.barraAvance(c, p.getAvance(), Colores.ROJO));
        t.addView(Ui.nota(c, p.getHechos() + " de " + p.getObjetivos().size() + " objetivos · " + p.getPeriodo()));
        return t;
    }

    public static LinearLayout tarjetaImplementacion(Context c, Proyecto p) {
        LinearLayout t = Ui.tarjeta(c);
        t.addView(Ui.tituloSeccion(c, "Implementación"));
        t.addView(Ui.filaDato(c, "Comunidad", p.getComunidad()));
        t.addView(Ui.filaDato(c, "Municipio", p.getMunicipio()));
        t.addView(Ui.filaDato(c, "Beneficiarios", String.valueOf(p.getBeneficiarios())));
        t.addView(Ui.filaDato(c, "Inicio", Fechas.corta(p.getInicio())));
        t.addView(Ui.filaDato(c, "Fin", p.getFin() != null ? Fechas.corta(p.getFin()) : "Sin definir"));
        return t;
    }

    /** Un objetivo con su casilla. Si es editable lleva fondo gris (se puede tocar). */
    public static LinearLayout filaObjetivo(Context c, Objetivo o, int n, boolean editable) {
        LinearLayout f = Ui.fila(c, 10);
        if (editable) {
            f.setBackground(Ui.conToque(Ui.redondo(Colores.FONDO, Ui.dp(c, 10))));
            f.setPadding(Ui.dp(c, 6), Ui.dp(c, 6), Ui.dp(c, 6), Ui.dp(c, 6));
        }
        f.addView(Ui.icono(c, o.isCumplido() ? R.drawable.ic_casilla : R.drawable.ic_casilla_vacia,
                o.isCumplido() ? Colores.VERDE : Colores.SUAVE, 26));
        LinearLayout col = Ui.columna(c, 0);
        col.addView(Ui.nota(c, "Objetivo " + n + " · " + (o.isCumplido() ? "cumplido" : "pendiente")));
        col.addView(Ui.texto(c, o.getTexto(), 16, Colores.TEXTO, Ui.MEDIA));
        f.addView(col, Ui.peso(1));
        return f;
    }

    /** Galería de 2 columnas, de la evidencia más nueva a la más antigua. */
    public static void galeriaEvidencias(Context c, LinearLayout destino, List<Evidencia> lista) {
        List<Evidencia> invertida = new ArrayList<>(lista);
        Collections.reverse(invertida);
        for (int i = 0; i < invertida.size(); i += 2) {
            LinearLayout fila = Ui.fila(c, 10);
            fila.setGravity(Gravity.TOP);
            for (int j = i; j < Math.min(i + 2, invertida.size()); j++) {
                Evidencia e = invertida.get(j);
                LinearLayout col = Ui.columna(c, 0);
                CajaProporcion caja = new CajaProporcion(c, 1f);
                caja.setBackground(Ui.redondo(Colores.BORDE, Ui.dp(c, 12)));
                caja.setClipToOutline(true);
                if (e.getFoto() != null) {
                    caja.addView(Ui.imagen(c, e.getFoto()), new FrameLayout.LayoutParams(MATCH, MATCH));
                }
                col.addView(caja);
                TextView comentario = Ui.texto(c, e.getComentario().trim().isEmpty() ? "Sin comentario" : e.getComentario(),
                        12, Colores.TEXTO, Ui.NORMAL);
                comentario.setMaxLines(2);
                col.addView(comentario);
                col.addView(Ui.nota(c, e.getAutor() + " · " + Fechas.corta(e.getFecha())));
                fila.addView(col, Ui.peso(1));
            }
            if (i + 1 >= invertida.size()) fila.addView(new View(c), Ui.peso(1));
            destino.addView(fila);
        }
    }

    /** Lista de implementaciones con su foto en miniatura (se usa en alumno, aliado y coordinador). */
    public static void listaImplementaciones(Context c, LinearLayout destino, List<Implementacion> lista) {
        for (Implementacion imp : lista) {
            LinearLayout f = Ui.fila(c, 12);
            f.setBackground(Ui.redondo(Colores.FONDO, Ui.dp(c, 12)));
            int p = Ui.dp(c, 10);
            f.setPadding(p, p, p, p);

            FrameLayout caja = new FrameLayout(c);
            caja.setBackground(Ui.redondo(Colores.BORDE, Ui.dp(c, 10)));
            caja.setClipToOutline(true);
            if (imp.getFoto() != null) {
                caja.addView(Ui.imagen(c, imp.getFoto()), new FrameLayout.LayoutParams(MATCH, MATCH));
            }
            f.addView(caja, new LinearLayout.LayoutParams(Ui.dp(c, 56), Ui.dp(c, 56)));

            LinearLayout col = Ui.columna(c, 0);
            TextView actividad = Ui.texto(c, imp.getActividad(), 16, Colores.TEXTO, Ui.MEDIA);
            actividad.setMaxLines(2);
            col.addView(actividad);
            col.addView(Ui.nota(c, imp.getTipo() + " · " + imp.getLugar()));
            col.addView(Ui.nota(c, Fechas.corta(imp.getFecha()) + " · " + imp.getBeneficiarios() + " personas"));
            if (!imp.getComentario().trim().isEmpty()) {
                TextView com = Ui.texto(c, "“" + imp.getComentario() + "”", 12, Colores.TEXTO, Ui.NORMAL);
                com.setMaxLines(2);
                col.addView(com);
            }
            f.addView(col, Ui.peso(1));
            destino.addView(f);
        }
    }
}
