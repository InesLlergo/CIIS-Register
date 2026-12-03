package mx.upaep.ciisregistry.ui.coord;

import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

import mx.upaep.ciisregistry.data.Mentor;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.ui.comun.Aviso;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** AltaMentor/claro. */
public class AltaMentorActivity extends Formulario {

    @Override
    protected String titulo() {
        return "Alta de mentor";
    }

    @Override
    protected String subtitulo() {
        return "Registra a un mentor y su tema.";
    }

    @Override
    protected String tipo() {
        return "mentor";
    }

    @Override
    protected void campos(LinearLayout c) {
        List<String> temas = new ArrayList<>();
        for (Mentor m : Repo.mentores) {
            if (!temas.contains(m.getTema())) temas.add(m.getTema());
        }

        Ui.CampoTexto nombre = Ui.campoTexto(this, "Nombre del mentor(a) *", "", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, 1);
        c.addView(nombre.vista);
        Ui.CampoTexto temaNuevo = Ui.campoTexto(this, "…o escribe un tema nuevo", "", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 1);
        // Si eligen un tema de la lista se borra el tema nuevo, y al revés
        Ui.CampoLista tema = Ui.campoLista(this, "Tema de mentoría *", temas, "", "Elige…", v -> {
            if (!v.isEmpty()) temaNuevo.edit.setText("");
        });
        c.addView(tema.vista);
        c.addView(temaNuevo.vista);
        temaNuevo.edit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() > 0) tema.limpiar();
            }
        });
        Ui.CampoTexto correo = Ui.campoTexto(this, "Correo del mentor", "", "Se usa para invitarlo en Calendar.",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, 1);
        c.addView(correo.vista);
        c.addView(Ui.nota(this, "Después asígnalo a estudiantes desde «Asignar mentoría»."));

        c.addView(Ui.botonPrimario(this, "Registrar mentor", 0, () -> {
            String n = nombre.valor().trim();
            String nuevo = temaNuevo.valor().trim();
            String t = nuevo.isEmpty() ? tema.valor() : nuevo;
            boolean repetido = false;
            for (Mentor m : Repo.mentores) {
                if (m.getNombre().equalsIgnoreCase(n)) repetido = true;
            }
            boolean temaExiste = false;
            for (String x : temas) {
                if (x.equalsIgnoreCase(nuevo)) temaExiste = true;
            }
            if (n.isEmpty() || t.isEmpty()) {
                mostrarAviso(FALTAN);
            } else if (repetido) {
                mostrarAviso(new Aviso("Mentor ya registrado", "Ya existe un mentor con ese nombre."));
            } else if (!nuevo.isEmpty() && temaExiste) {
                mostrarAviso(new Aviso("El tema ya existe", "«" + nuevo + "» ya está en la lista; selecciónalo en lugar de escribirlo."));
            } else {
                Repo.mentores.add(new Mentor(n, t, correo.valor().trim()));
                exito();
            }
        }));
    }
}
