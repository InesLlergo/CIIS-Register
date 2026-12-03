package mx.upaep.ciisregistry.ui.comun;

import android.content.Context;
import android.widget.FrameLayout;

/**
 * FrameLayout que mide su alto según su ancho (por ejemplo 16:9 o 1:1),
 * como Modifier.aspectRatio() de Compose. Se usa para las fotos.
 */
public class CajaProporcion extends FrameLayout {
    private final float proporcion; // ancho / alto

    public CajaProporcion(Context context, float proporcion) {
        super(context);
        this.proporcion = proporcion;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int ancho = MeasureSpec.getSize(widthMeasureSpec);
        int alto = Math.round(ancho / proporcion);
        super.onMeasure(MeasureSpec.makeMeasureSpec(ancho, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(alto, MeasureSpec.EXACTLY));
    }
}
