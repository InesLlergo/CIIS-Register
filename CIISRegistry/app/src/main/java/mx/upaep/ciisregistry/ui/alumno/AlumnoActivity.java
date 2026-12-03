package mx.upaep.ciisregistry.ui.alumno;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.RegistrarImplementacionActivity;
import mx.upaep.ciisregistry.data.Aliado;
import mx.upaep.ciisregistry.data.Estudiante;
import mx.upaep.ciisregistry.data.Fechas;
import mx.upaep.ciisregistry.data.Implementacion;
import mx.upaep.ciisregistry.data.Mentoria;
import mx.upaep.ciisregistry.data.Objetivo;
import mx.upaep.ciisregistry.data.Proyecto;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.ui.comun.Colores;
import mx.upaep.ciisregistry.ui.comun.ExitoActivity;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.SeccionesProyecto;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** SesiónAlumno / AlumnoProgreso / AlumnoMentorias: página del alumno con 3 pestañas. */
public class AlumnoActivity extends Pantalla {

    private String nuevoObjetivo = "";

    @Override
    protected void crear(Bundle savedInstanceState) {
        usarPantallaSesion("alumno", new String[]{"General", "Progreso", "Mentorías"});
    }

    @Override
    protected boolean reconstruirAlVolver() {
        return true;
    }

    @Override
    protected void construir(LinearLayout c) {
        switch (pestana) {
            case 0:
                general(c);
                break;
            case 1:
                progreso(c);
                break;
            default:
                mentorias(c);
        }
    }

    /** Intent explícito: abre la pantalla de registro de implementación (Java + XML). */
    private void abrirRegistroImplementacion() {
        abrir(RegistrarImplementacionActivity.class);
    }

    /* ---------- General ---------- */
    private void general(LinearLayout c) {
        Estudiante e = Repo.getAlumno();
        Proyecto p = Repo.proyecto(e.getProyectoId());

        LinearLayout perfil = Ui.tarjeta(this);
        LinearLayout arriba = Ui.fila(this, 14);
        // Foto con el botoncito de cámara: abre "Foto de perfil"
        FrameLayout foto = new FrameLayout(this);
        foto.addView(Ui.fotoRedonda(this, e.getFoto(), Ui.iniciales(e.getNombre()), 72));
        FrameLayout camara = Ui.iconoEnCirculo(this, R.drawable.ic_camara, Colores.TARJETA, Colores.ROJO, 26, 15);
        foto.addView(camara, new FrameLayout.LayoutParams(Ui.dp(this, 26), Ui.dp(this, 26), Gravity.BOTTOM | Gravity.END));
        foto.setContentDescription("Cambiar foto");
        foto.setOnClickListener(v -> abrir(FotoPerfilActivity.class));
        arriba.addView(foto, Ui.ajustado());
        LinearLayout nombre = Ui.columna(this, 0);
        nombre.addView(Ui.tituloSeccion(this, "Mi perfil"));
        nombre.addView(Ui.texto(this, e.getNombre(), 16, Colores.TEXTO, Ui.MEDIA));
        arriba.addView(nombre, Ui.peso(1));
        perfil.addView(arriba);

        perfil.addView(Ui.filaDato(this, "Matrícula", e.getMatricula()));
        perfil.addView(Ui.filaDato(this, "Correo", e.getCorreo()));
        perfil.addView(Ui.filaDato(this, "Programa", e.getPrograma()));
        perfil.addView(Ui.filaDato(this, "Generación", String.valueOf(e.getGeneracion())));
        perfil.addView(Ui.filaDato(this, "Frecuencia de sesión", e.getFrecuencia()));
        perfil.addView(Ui.filaDato(this, "Estatus", e.getEstatus()));
        perfil.addView(Ui.filaDato(this, "Rol en el proyecto", e.getRol().trim().isEmpty() ? "—" : e.getRol()));
        // Opción del perfil: registrar una implementación con foto de la cámara
        if (p != null) {
            perfil.addView(Ui.itemLista(this, "Registrar implementación", "Sube lo que hizo tu equipo con foto de evidencia",
                    R.drawable.ic_camara, Colores.ROJO, null, this::abrirRegistroImplementacion));
        }
        c.addView(perfil);

        if (p != null) {
            List<Implementacion> mias = Repo.implementacionesDe(p);
            if (!mias.isEmpty()) {
                LinearLayout t = Ui.tarjeta(this);
                t.addView(Ui.tituloSeccion(this, "Implementaciones registradas"));
                SeccionesProyecto.listaImplementaciones(this, t, mias.subList(0, Math.min(3, mias.size())));
                if (mias.size() > 3) t.addView(Ui.nota(this, "y " + (mias.size() - 3) + " más en la pestaña Progreso"));
                c.addView(t);
            }
        }

        c.addView(Ui.tituloSeccion(this, "Mi proyecto"));
        if (p != null) {
            c.addView(Ui.tarjetaProyecto(this, p, () -> abrir(AlumnoProyectoActivity.class), null));
            LinearLayout t = Ui.tarjeta(this);
            t.addView(Ui.filaDato(this, "Integrantes activos", String.valueOf(Repo.integrantesActivos(p))));
            c.addView(t);
        } else {
            LinearLayout t = Ui.tarjeta(this);
            t.addView(Ui.textoSuave(this, "Aún no tienes un proyecto asignado. Tu coordinador(a) te asignará uno."));
            c.addView(t);
        }

        LinearLayout acomp = Ui.tarjeta(this);
        acomp.addView(Ui.tituloSeccion(this, "Persona de acompañamiento"));
        acomp.addView(Ui.itemLista(this, Repo.coordinador.getNombre(),
                Repo.coordinador.getPuesto() + " · " + Repo.coordinador.getArea(), R.drawable.ic_grupo, Colores.ROJO, null, null));
        c.addView(acomp);

        if (p != null) c.addView(Ui.botonPrimario(this, "Subir evidencia", R.drawable.ic_camara, () -> abrir(SubirEvidenciaActivity.class)));
        c.addView(Ui.botonSecundario(this, "Ver mi progreso", 0, () -> cambiarPestana(1)));
    }

    /* ---------- Progreso ---------- */
    private void progreso(LinearLayout c) {
        Estudiante e = Repo.getAlumno();
        Proyecto p = Repo.proyecto(e.getProyectoId());
        if (p == null) {
            LinearLayout t = Ui.tarjeta(this);
            t.addView(Ui.textoSuave(this, "Cuando tengas proyecto, aquí verás su avance."));
            c.addView(t);
            return;
        }
        LinearLayout cab = Ui.columna(this, 0);
        cab.addView(Ui.titular(this, p.getNombre()));
        cab.addView(Ui.textoSuave(this, p.getOds()));
        c.addView(cab);

        c.addView(SeccionesProyecto.tarjetaAvance(this, p));

        LinearLayout obj = Ui.tarjeta(this);
        obj.addView(Ui.tituloSeccion(this, "Objetivos del equipo"));
        obj.addView(Ui.nota(this, "Marca los objetivos que ya cumplieron. El avance se calcula solo."));
        for (int i = 0; i < p.getObjetivos().size(); i++) {
            Objetivo o = p.getObjetivos().get(i);
            LinearLayout fila = SeccionesProyecto.filaObjetivo(this, o, i + 1, true);
            if (!p.isArchivado()) {
                fila.setOnClickListener(v -> {
                    o.setCumplido(!o.isCumplido());
                    refrescar();
                });
            }
            obj.addView(fila);
        }
        Ui.CampoTexto campo = Ui.campoTexto(this, "Nuevo objetivo", nuevoObjetivo, null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 1);
        campo.edit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                nuevoObjetivo = s.toString();
            }
        });
        obj.addView(campo.vista);
        obj.addView(Ui.botonSecundario(this, "Agregar objetivo", R.drawable.ic_agregar, () -> {
            if (!nuevoObjetivo.trim().isEmpty()) {
                p.getObjetivos().add(new Objetivo(nuevoObjetivo.trim(), false));
                nuevoObjetivo = "";
                refrescar();
            }
        }));
        c.addView(obj);

        c.addView(SeccionesProyecto.tarjetaImplementacion(this, p));

        LinearLayout imps = Ui.tarjeta(this);
        imps.addView(Ui.tituloSeccion(this, "Implementaciones del equipo"));
        List<Implementacion> lista = Repo.implementacionesDe(p);
        if (lista.isEmpty()) imps.addView(Ui.textoSuave(this, "Aún no registran implementaciones."));
        else SeccionesProyecto.listaImplementaciones(this, imps, lista);
        imps.addView(Ui.botonSecundario(this, "Registrar implementación", R.drawable.ic_camara, this::abrirRegistroImplementacion));
        c.addView(imps);

        LinearLayout equipo = Ui.tarjeta(this);
        equipo.addView(Ui.tituloSeccion(this, "Equipo"));
        for (Estudiante i : Repo.integrantes(p)) {
            equipo.addView(Ui.itemLista(this, i.getNombre(), i.getRol(), R.drawable.ic_persona, Colores.ROJO, null, null));
        }
        c.addView(equipo);

        LinearLayout aliados = Ui.tarjeta(this);
        aliados.addView(Ui.tituloSeccion(this, "Aliados que apoyan"));
        List<Aliado> al = Repo.aliadosDe(p);
        if (al.isEmpty()) aliados.addView(Ui.textoSuave(this, "Aún no hay aliados."));
        for (Aliado a : al) {
            aliados.addView(Ui.itemLista(this, a.getNombre(), "Tipo de aliado: " + a.getTipo(), R.drawable.ic_grupo, Colores.AZUL, null, null));
        }
        c.addView(aliados);

        c.addView(Ui.botonSecundario(this, "Ver mi proyecto y evidencias", 0, () -> abrir(AlumnoProyectoActivity.class)));
    }

    /* ---------- Mentorías ---------- */
    private void mentorias(LinearLayout c) {
        Estudiante e = Repo.getAlumno();
        List<Mentoria> todas = Repo.mentoriasDe(e.getMatricula());
        Mentoria proxima = null;
        for (Mentoria m : todas) {
            if (!m.getFecha().isBefore(Repo.hoy())) {
                proxima = m;
                break;
            }
        }

        LinearLayout t = Ui.tarjeta(this);
        t.addView(Ui.tituloSeccion(this, "Próxima mentoría"));
        if (proxima != null) {
            final Mentoria m = proxima;
            t.addView(Ui.texto(this, Fechas.larga(m.getFecha()), 22, Colores.ROJO, Ui.NEGRITA));
            t.addView(Ui.texto(this, m.getMentor() + " · " + m.getTema(), 16, Colores.TEXTO, Ui.MEDIA));
            t.addView(Ui.textoSuave(this, "Hora: " + m.getHora()));
            t.addView(Ui.botonSecundario(this, "Cancelar asesoría", R.drawable.ic_evento_cancelado, () -> confirmarCancelar(m)));
        } else {
            t.addView(Ui.textoSuave(this, "No tienes mentorías próximas."));
        }
        c.addView(t);

        c.addView(Ui.botonPrimario(this, "Agendar asesoría", R.drawable.ic_evento, () -> abrir(AgendarAsesoriaActivity.class)));
        c.addView(Ui.textoSuave(this, "Frecuencia de sesiones: " + e.getFrecuencia()));
        c.addView(Ui.tituloSeccion(this, "Historial"));

        List<Mentoria> resto = new ArrayList<>(todas);
        resto.remove(proxima);
        resto.sort((a, b) -> b.getFecha().compareTo(a.getFecha()));
        if (resto.isEmpty()) c.addView(Ui.textoSuave(this, "Sin más mentorías."));
        for (Mentoria m : resto) {
            boolean pasada = m.getFecha().isBefore(Repo.hoy());
            c.addView(Ui.itemLista(this, Fechas.larga(m.getFecha()) + " · " + m.getHora(), m.getMentor() + " · " + m.getTema(),
                    R.drawable.ic_evento, pasada ? Colores.SUAVE : Colores.AMBAR,
                    Ui.nota(this, pasada ? "Realizada" : "Agendada"),
                    pasada ? null : () -> confirmarCancelar(m)));
        }
    }

    private void confirmarCancelar(Mentoria m) {
        Ui.confirmar(this, "¿Cancelar la asesoría?",
                Fechas.larga(m.getFecha()) + " a las " + m.getHora() + " con " + m.getMentor() + ". Se avisará al mentor por correo.",
                "Sí, cancelar", "No, conservarla", () -> {
                    m.setCancelada(true);
                    ExitoActivity.abrir(this, ExitoActivity.CANCELADA, null);
                });
    }
}
