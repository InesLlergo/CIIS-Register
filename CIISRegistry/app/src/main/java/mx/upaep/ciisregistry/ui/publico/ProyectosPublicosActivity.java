package mx.upaep.ciisregistry.ui.publico;

import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;

import java.util.List;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Proyecto;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** Proyectos y evidencias: carrusel público con el nombre y la foto de cada proyecto activo. */
public class ProyectosPublicosActivity extends Pantalla {

    @Override
    protected boolean requiereSesion() {
        return false;
    }

    @Override
    protected void crear(Bundle savedInstanceState) {
        setContentView(R.layout.activity_proyectos_publicos);
        ajustarABarras(findViewById(R.id.raiz), null);
        ((TextView) findViewById(R.id.txtLogo)).setText(Ui.logo(false));
        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());
        findViewById(R.id.btnVolverBienvenida).setOnClickListener(v -> finish());

        ViewPager2 pager = findViewById(R.id.pager);
        pager.setAdapter(new Adaptador(Repo.proyectosActivos()));
        // Se asoma un poco la tarjeta anterior y la siguiente
        RecyclerView rv = (RecyclerView) pager.getChildAt(0);
        int lado = Ui.dp(this, 28);
        rv.setPadding(lado, 0, lado, 0);
        rv.setClipToPadding(false);
        pager.setPageTransformer(new MarginPageTransformer(Ui.dp(this, 14)));
    }

    /** Adaptador del carrusel: crea una tarjeta (item_proyecto_publico.xml) por proyecto. */
    private static class Adaptador extends RecyclerView.Adapter<Adaptador.Tarjeta> {
        private final List<Proyecto> lista;

        Adaptador(List<Proyecto> lista) {
            this.lista = lista;
        }

        static class Tarjeta extends RecyclerView.ViewHolder {
            final View caja;
            final View tarjeta;
            final ImageView imgFoto;
            final View sinFoto;
            final TextView txtInicial;
            final TextView txtNombre;
            final TextView txtContador;

            Tarjeta(View v) {
                super(v);
                caja = v.findViewById(R.id.caja);
                tarjeta = v.findViewById(R.id.tarjeta);
                imgFoto = v.findViewById(R.id.imgFoto);
                sinFoto = v.findViewById(R.id.sinFoto);
                txtInicial = v.findViewById(R.id.txtInicial);
                txtNombre = v.findViewById(R.id.txtNombre);
                txtContador = v.findViewById(R.id.txtContador);
                tarjeta.setClipToOutline(true);
            }
        }

        @NonNull
        @Override
        public Tarjeta onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_proyecto_publico, parent, false);
            return new Tarjeta(v);
        }

        @Override
        public void onBindViewHolder(@NonNull Tarjeta t, int i) {
            Proyecto p = lista.get(i);
            // Degradado con el color del proyecto
            GradientDrawable degradado = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{ColorUtils.setAlphaComponent(p.getColor(), 140), p.getColor()});
            t.caja.setBackground(degradado);

            Bitmap foto = p.getFotoProyecto();
            if (foto != null) {
                t.imgFoto.setImageBitmap(foto);
                t.imgFoto.setVisibility(View.VISIBLE);
                t.sinFoto.setVisibility(View.GONE);
            } else {
                t.imgFoto.setVisibility(View.GONE);
                t.sinFoto.setVisibility(View.VISIBLE);
                t.txtInicial.setText(p.getNombre().substring(0, 1));
            }
            t.txtNombre.setText(p.getNombre());
            t.txtContador.setText("Proyecto " + (i + 1) + " de " + lista.size());
        }

        @Override
        public int getItemCount() {
            return lista.size();
        }
    }
}
