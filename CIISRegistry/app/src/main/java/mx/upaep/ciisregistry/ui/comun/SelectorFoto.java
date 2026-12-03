package mx.upaep.ciisregistry.ui.comun;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import java.io.InputStream;
import java.util.function.Consumer;

/**
 * Obtener una foto con la cámara o de la galería (sensor de cámara del Figma).
 * Se debe crear en onCreate (o crear()), porque registra los "launchers" de resultados.
 */
public class SelectorFoto {
    private final ComponentActivity activity;
    private final ActivityResultLauncher<Void> camara;
    private final ActivityResultLauncher<String> permisoCamara;
    private final ActivityResultLauncher<PickVisualMediaRequest> galeria;

    public SelectorFoto(ComponentActivity activity, Consumer<Bitmap> onFoto) {
        this.activity = activity;
        // Cámara del sistema (devuelve una foto pequeña)
        camara = activity.registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bmp -> {
            if (bmp != null) onFoto.accept(bmp);
        });
        // Como la app declara el permiso CAMERA, primero hay que pedirlo al sistema
        permisoCamara = activity.registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
            if (concedido) {
                camara.launch(null);
            } else {
                Toast.makeText(activity, "Sin permiso de cámara no se puede tomar la foto. Actívalo en Ajustes.",
                        Toast.LENGTH_LONG).show();
            }
        });
        // Galería: selector de fotos del sistema
        galeria = activity.registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri != null) {
                Bitmap foto = cargarFoto(activity, uri, 1200);
                if (foto != null) onFoto.accept(foto);
            }
        });
    }

    public void camara() {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            camara.launch(null);
        } else {
            permisoCamara.launch(Manifest.permission.CAMERA);
        }
    }

    public void galeria() {
        galeria.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }

    /** Lee la imagen reducida (máx. ~1200 px) para no llenar la memoria. */
    public static Bitmap cargarFoto(Context context, Uri uri, int maximo) {
        try {
            BitmapFactory.Options opciones = new BitmapFactory.Options();
            opciones.inJustDecodeBounds = true;
            try (InputStream entrada = context.getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(entrada, null, opciones);
            }
            int escala = 1;
            while (opciones.outWidth / escala > maximo || opciones.outHeight / escala > maximo) escala *= 2;
            BitmapFactory.Options finales = new BitmapFactory.Options();
            finales.inSampleSize = escala;
            try (InputStream entrada = context.getContentResolver().openInputStream(uri)) {
                return BitmapFactory.decodeStream(entrada, null, finales);
            }
        } catch (Exception e) {
            return null;
        }
    }
}
