package mx.upaep.ciisregistry.ui.comun;

import android.app.Activity;
import android.content.Intent;

import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.data.Rol;
import mx.upaep.ciisregistry.ui.aliado.AliadoActivity;
import mx.upaep.ciisregistry.ui.alumno.AlumnoActivity;
import mx.upaep.ciisregistry.ui.coord.CoordActivity;
import mx.upaep.ciisregistry.ui.publico.BienvenidaActivity;

/**
 * Navegación entre Activities con Intents explícitos
 * (reemplaza al NavHost de Compose que estaba en AppActivity).
 */
public final class Navegar {

    static final String EXTRA_SIGUIENTE = "siguiente";

    private Navegar() {
    }

    /** Abre la bienvenida y borra todas las pantallas anteriores. */
    public static void aBienvenida(Activity a) {
        Intent intent = new Intent(a, BienvenidaActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        a.startActivity(intent);
        a.finish();
    }

    /** Cerrar sesión. */
    public static void salir(Activity a) {
        Repo.cerrarSesion();
        aBienvenida(a);
    }

    /** Después de iniciar sesión: abre la página del rol (la bienvenida queda atrás). */
    public static void inicioDeRol(Activity a, Rol rol) {
        Class<?> destino;
        switch (rol) {
            case ALUMNO:
                destino = AlumnoActivity.class;
                break;
            case ALIADO:
                destino = AliadoActivity.class;
                break;
            default:
                destino = CoordActivity.class;
        }
        a.startActivity(new Intent(a, destino));
        a.finish(); // cierra el login
    }

    /** Regresa a una pantalla que ya está abierta atrás (cierra las que están encima). */
    public static void volverA(Activity a, Class<?> destino) {
        volverA(a, destino, null);
    }

    /** Igual, pero después abre "siguiente" encima de ella. */
    public static void volverA(Activity a, Class<?> destino, Intent siguiente) {
        Intent intent = new Intent(a, destino);
        // CLEAR_TOP cierra lo que está encima; SINGLE_TOP conserva la pantalla (y su pestaña)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        if (siguiente != null) intent.putExtra(EXTRA_SIGUIENTE, siguiente);
        a.startActivity(intent);
    }
}
