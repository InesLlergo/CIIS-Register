package mx.upaep.ciisregistry.ui.alumno;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Estudiante;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.SelectorFoto;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** FotoPerfil/claro (sensor: cámara o galería). */
public class FotoPerfilActivity extends Pantalla {

    private SelectorFoto selector;
    private Bitmap foto;
    private FrameLayout marco;
    private LinearLayout btnGuardar;

    @Override
    protected void crear(Bundle savedInstanceState) {
        selector = new SelectorFoto(this, this::mostrarFoto);
        foto = Repo.getAlumno().getFoto();
        usarPantallaDesplazable();
        refrescar();
    }

    @Override
    protected void construir(LinearLayout c) {
        Estudiante e = Repo.getAlumno();
        c.addView(Ui.encabezado(this, "Foto de perfil", "Toma una foto o elige una de tu galería.", "Volver", this::finish));

        marco = new FrameLayout(this);
        c.addView(marco);
        c.addView(Ui.botonSecundario(this, "Tomar foto", R.drawable.ic_camara, selector::camara));
        c.addView(Ui.botonSecundario(this, "Elegir de la galería", R.drawable.ic_galeria, selector::galeria));
        btnGuardar = Ui.botonPrimario(this, "Guardar foto", 0, () -> {
            e.setFoto(foto);
            finish();
        });
        c.addView(btnGuardar);
        mostrarFoto(foto);
    }

    private void mostrarFoto(Bitmap bmp) {
        foto = bmp;
        if (marco == null) return;
        marco.removeAllViews();
        FrameLayout redonda = Ui.fotoRedonda(this, foto, Ui.iniciales(Repo.getAlumno().getNombre()), 180);
        marco.addView(redonda, new FrameLayout.LayoutParams(Ui.dp(this, 180), Ui.dp(this, 180), Gravity.CENTER));
        btnGuardar.setEnabled(foto != null);
    }
}
