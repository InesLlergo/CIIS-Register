package mx.upaep.ciisregistry.ui.alumno;

import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Estudiante;
import mx.upaep.ciisregistry.data.Evidencia;
import mx.upaep.ciisregistry.data.Proyecto;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.ui.comun.Aviso;
import mx.upaep.ciisregistry.ui.comun.CajaProporcion;
import mx.upaep.ciisregistry.ui.comun.Colores;
import mx.upaep.ciisregistry.ui.comun.ExitoActivity;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.SelectorFoto;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** Subir evidencia: foto (cámara o galería) y comentario. */
public class SubirEvidenciaActivity extends Pantalla {

    private SelectorFoto selector;
    private Bitmap foto;
    private ImageView vistaPrevia;
    private TextView sinFoto;

    @Override
    protected void crear(Bundle savedInstanceState) {
        selector = new SelectorFoto(this, this::mostrarFoto);
        usarPantallaDesplazable();
        refrescar();
    }

    @Override
    protected void construir(LinearLayout c) {
        Estudiante e = Repo.getAlumno();
        Proyecto p = Repo.proyecto(e.getProyectoId());
        if (p == null) {
            finish();
            return;
        }
        c.addView(Ui.encabezado(this, "Subir evidencia", "Proyecto: " + p.getNombre(), "Volver", this::finish));
        c.addView(Ui.texto(this, "Toma o elige una foto de tu avance", 16, Colores.TEXTO, Ui.MEDIA));
        c.addView(Ui.filaDeDos(this,
                Ui.botonSecundario(this, "Tomar foto", R.drawable.ic_camara, selector::camara),
                Ui.botonSecundario(this, "Galería", R.drawable.ic_galeria, selector::galeria)));
        c.addView(Ui.tituloSeccion(this, "Vista previa"));

        CajaProporcion caja = new CajaProporcion(this, 4f / 3f);
        GradientDrawable fondo = Ui.redondo(Colores.TARJETA, Ui.dp(this, 16));
        fondo.setStroke(Ui.dp(this, 1), Colores.BORDE);
        caja.setBackground(fondo);
        caja.setClipToOutline(true);
        vistaPrevia = new ImageView(this);
        vistaPrevia.setScaleType(ImageView.ScaleType.CENTER_CROP);
        caja.addView(vistaPrevia, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        sinFoto = Ui.textoSuave(this, "Aquí aparecerá tu foto");
        caja.addView(sinFoto, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        c.addView(caja);
        mostrarFoto(foto);

        Ui.CampoTexto comentario = Ui.campoTexto(this, "Comentario (opcional): ¿qué avanzaron hoy?", "", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 3);
        c.addView(comentario.vista);

        c.addView(Ui.botonPrimario(this, "Enviar evidencia", 0, () -> {
            if (foto == null) {
                mostrarAviso(new Aviso("Falta la foto", "Toma o elige una foto antes de enviar la evidencia."));
            } else {
                p.getEvidencias().add(new Evidencia(foto, comentario.valor().trim(), e.getNombre().split(" ")[0], Repo.hoy()));
                ExitoActivity.abrir(this, ExitoActivity.EVIDENCIA, null);
                finish();
            }
        }));
    }

    private void mostrarFoto(Bitmap bmp) {
        foto = bmp;
        if (vistaPrevia == null) return;
        vistaPrevia.setImageBitmap(bmp);
        sinFoto.setVisibility(bmp == null ? View.VISIBLE : View.GONE);
    }
}
