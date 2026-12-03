package mx.upaep.ciisregistry.ui.publico;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** SesiónNoLograda/claro -> RecuperarCuenta/claro. */
public class RecuperarActivity extends Pantalla {

    private static final String CLAVE_ENVIADO = "enviado";
    private boolean enviado = false;

    @Override
    protected boolean requiereSesion() {
        return false;
    }

    @Override
    protected void crear(Bundle savedInstanceState) {
        setContentView(R.layout.activity_recuperar);
        ajustarABarras(findViewById(R.id.raiz), null);
        ((TextView) findViewById(R.id.txtLogo)).setText(Ui.logo(false));

        EditText etCorreo = findViewById(R.id.etCorreo);
        TextView txtError = findViewById(R.id.txtError);

        findViewById(R.id.txtRegresar).setOnClickListener(v -> finish());
        findViewById(R.id.btnRegresar).setOnClickListener(v -> finish());
        findViewById(R.id.btnReestablecer).setOnClickListener(v -> {
            boolean valido = Patterns.EMAIL_ADDRESS.matcher(etCorreo.getText().toString().trim()).matches();
            txtError.setVisibility(valido ? View.GONE : View.VISIBLE);
            if (valido) mostrarEnviado(true);
        });

        mostrarEnviado(savedInstanceState != null && savedInstanceState.getBoolean(CLAVE_ENVIADO));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(CLAVE_ENVIADO, enviado);
    }

    private void mostrarEnviado(boolean enviado) {
        this.enviado = enviado;
        findViewById(R.id.paso1).setVisibility(enviado ? View.GONE : View.VISIBLE);
        findViewById(R.id.paso2).setVisibility(enviado ? View.VISIBLE : View.GONE);
    }
}
