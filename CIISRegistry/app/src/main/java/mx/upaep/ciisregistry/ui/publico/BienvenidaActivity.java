package mx.upaep.ciisregistry.ui.publico;

import android.os.Bundle;
import android.widget.TextView;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.Ui;

/**
 * Bienvenida/claro: primera pantalla después del splash.
 * Desde aquí se ven los proyectos públicos o se inicia sesión (Intents explícitos).
 */
public class BienvenidaActivity extends Pantalla {

    @Override
    protected boolean requiereSesion() {
        return false;
    }

    @Override
    protected void crear(Bundle savedInstanceState) {
        setContentView(R.layout.activity_bienvenida);
        ajustarABarras(findViewById(R.id.raiz), findViewById(R.id.barraSuperior));
        ((TextView) findViewById(R.id.txtLogo)).setText(Ui.logo(false));

        findViewById(R.id.btnVerProyectos).setOnClickListener(v -> abrir(ProyectosPublicosActivity.class));
        findViewById(R.id.btnIniciar).setOnClickListener(v -> abrir(LoginActivity.class));
    }
}
