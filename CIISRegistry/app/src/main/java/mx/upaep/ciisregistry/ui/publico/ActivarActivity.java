package mx.upaep.ciisregistry.ui.publico;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.data.ResultadoActivar;
import mx.upaep.ciisregistry.ui.comun.Aviso;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** Activar cuenta: alumnos y aliados que registró la coordinación crean su contraseña. */
public class ActivarActivity extends Pantalla {

    private static final String CLAVE_VERIFICADO = "verificado";

    private EditText etCorreo;
    private EditText etContrasena;
    private EditText etConfirmar;
    private View paso1;
    private View paso2;
    private boolean verificado = false;

    @Override
    protected boolean requiereSesion() {
        return false;
    }

    @Override
    protected void crear(Bundle savedInstanceState) {
        setContentView(R.layout.activity_activar);
        ajustarABarras(findViewById(R.id.raiz), null);
        ((TextView) findViewById(R.id.txtLogo)).setText(Ui.logo(false));

        etCorreo = findViewById(R.id.etCorreo);
        etContrasena = findViewById(R.id.etContrasena);
        etConfirmar = findViewById(R.id.etConfirmar);
        paso1 = findViewById(R.id.paso1);
        paso2 = findViewById(R.id.paso2);

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());
        findViewById(R.id.btnContinuar).setOnClickListener(v -> continuar());
        findViewById(R.id.btnActivar).setOnClickListener(v -> activar());
        findViewById(R.id.btnOtroCorreo).setOnClickListener(v -> {
            etContrasena.setText("");
            etConfirmar.setText("");
            mostrarPaso(false);
        });

        mostrarPaso(savedInstanceState != null && savedInstanceState.getBoolean(CLAVE_VERIFICADO));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(CLAVE_VERIFICADO, verificado);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        mostrarPaso(verificado); // el correo ya se restauró: actualiza "Crea la contraseña para…"
    }

    private void mostrarPaso(boolean verificado) {
        this.verificado = verificado;
        paso1.setVisibility(verificado ? View.GONE : View.VISIBLE);
        paso2.setVisibility(verificado ? View.VISIBLE : View.GONE);
        ((TextView) findViewById(R.id.txtCrear)).setText("Crea la contraseña para " + correo() + ".");
    }

    private String correo() {
        return etCorreo.getText().toString().trim();
    }

    private Aviso avisoDe(ResultadoActivar r) {
        switch (r) {
            case NO_REGISTRADO:
                return new Aviso("Correo no registrado",
                        "Solo pueden activar su cuenta los alumnos y aliados que registró la coordinación. Revisa tu correo o habla con el CIIS.");
            case YA_ACTIVA:
                return new Aviso("Tu cuenta ya está activa", "Inicia sesión con tu contraseña. Si la olvidaste, usa «¿No logras ingresar?».");
            case INACTIVA:
                return new Aviso("Cuenta inactiva", "Tu registro no está activo. Habla con la coordinación del CIIS.");
            default:
                return null; // OK
        }
    }

    private void continuar() {
        Aviso aviso;
        if (correo().isEmpty()) {
            aviso = new Aviso("Campos vacíos", "Escribe tu correo.");
        } else if (!Patterns.EMAIL_ADDRESS.matcher(correo()).matches()) {
            aviso = new Aviso("Correo no válido", "Escribe un correo válido, por ejemplo nombre@upaep.mx.");
        } else {
            aviso = avisoDe(Repo.puedeActivar(correo()));
        }
        if (aviso == null) mostrarPaso(true);
        else mostrarAviso(aviso);
    }

    private void activar() {
        String contrasena = etContrasena.getText().toString();
        String confirmar = etConfirmar.getText().toString();
        Aviso aviso;
        if (contrasena.isEmpty() || confirmar.isEmpty()) {
            aviso = new Aviso("Campos vacíos", "Escribe y confirma tu contraseña.");
        } else if (contrasena.length() < 8 || !tieneLetra(contrasena) || !tieneNumero(contrasena)) {
            aviso = new Aviso("Contraseña muy débil", "Usa al menos 8 caracteres, con letras y números.");
        } else if (!contrasena.equals(confirmar)) {
            aviso = new Aviso("Las contraseñas no coinciden", "Escribe la misma contraseña en los dos campos.");
        } else {
            aviso = avisoDe(Repo.activarCuenta(correo(), contrasena));
        }
        if (aviso != null) {
            mostrarAviso(aviso);
        } else {
            // Al cerrar el aviso regresa al inicio de sesión
            Ui.aviso(this, new Aviso("¡Cuenta activada!", "Ya puedes iniciar sesión con tu correo y tu contraseña nueva.", true),
                    "Iniciar sesión", this::finish);
        }
    }

    private static boolean tieneLetra(String s) {
        for (char c : s.toCharArray()) if (Character.isLetter(c)) return true;
        return false;
    }

    private static boolean tieneNumero(String s) {
        for (char c : s.toCharArray()) if (Character.isDigit(c)) return true;
        return false;
    }
}
