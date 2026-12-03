package mx.upaep.ciisregistry.ui.publico;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.data.ResultadoLogin;
import mx.upaep.ciisregistry.ui.comun.Aviso;
import mx.upaep.ciisregistry.ui.comun.Navegar;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** InicioSesion/claro + ErrorInicioSesion/claro. */
public class LoginActivity extends Pantalla {

    private EditText etCorreo;
    private EditText etContrasena;

    @Override
    protected boolean requiereSesion() {
        return false;
    }

    @Override
    protected void crear(Bundle savedInstanceState) {
        setContentView(R.layout.activity_login);
        ajustarABarras(findViewById(R.id.raiz), null);
        ((TextView) findViewById(R.id.txtLogo)).setText(Ui.logo(false));

        etCorreo = findViewById(R.id.etCorreo);
        etContrasena = findViewById(R.id.etContrasena);

        // Al escribir de nuevo se quita el borde rojo de error
        TextWatcher quitarError = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                marcarError(false);
            }
        };
        etCorreo.addTextChangedListener(quitarError);
        etContrasena.addTextChangedListener(quitarError);

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());
        findViewById(R.id.btnEntrar).setOnClickListener(v -> intentar());
        findViewById(R.id.txtOlvide).setOnClickListener(v -> abrir(RecuperarActivity.class));
        findViewById(R.id.txtActivar).setOnClickListener(v -> abrir(ActivarActivity.class));
    }

    private void intentar() {
        String usuario = etCorreo.getText().toString();
        String contrasena = etContrasena.getText().toString();
        Aviso aviso;
        if (usuario.trim().isEmpty() || contrasena.trim().isEmpty()) {
            aviso = new Aviso("Campos vacíos", "Escribe tu correo y tu contraseña.");
        } else {
            ResultadoLogin r = Repo.iniciarSesion(usuario, contrasena);
            switch (r) {
                case OK:
                    Navegar.inicioDeRol(this, Repo.getRol());
                    return;
                case SIN_ACTIVAR:
                    aviso = new Aviso("Cuenta sin activar",
                            "Tu correo ya está registrado, pero aún no creas tu contraseña. Toca «¿Primera vez? Activa tu cuenta».");
                    break;
                case INACTIVA:
                    aviso = new Aviso("Cuenta inactiva", "Tu registro no está activo. Habla con la coordinación del CIIS.");
                    break;
                default:
                    aviso = new Aviso("Error al iniciar sesión", "El correo o la contraseña no son correctos. Inténtalo de nuevo.");
            }
        }
        mostrarAviso(aviso);
        marcarError(true);
    }

    private void marcarError(boolean error) {
        int fondo = error ? R.drawable.bg_campo_error : R.drawable.bg_campo_texto;
        for (EditText e : new EditText[]{etCorreo, etContrasena}) {
            int l = e.getPaddingLeft(), t = e.getPaddingTop(), r = e.getPaddingRight(), b = e.getPaddingBottom();
            e.setBackgroundResource(fondo);
            e.setPadding(l, t, r, b);
        }
    }
}
