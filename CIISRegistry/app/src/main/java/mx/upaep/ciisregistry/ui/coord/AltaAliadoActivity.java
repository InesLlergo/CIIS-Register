package mx.upaep.ciisregistry.ui.coord;

import android.text.InputType;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

import mx.upaep.ciisregistry.data.Aliado;
import mx.upaep.ciisregistry.data.Limites;
import mx.upaep.ciisregistry.data.Proyecto;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.ui.comun.Aviso;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** AltaAliado/claro. */
public class AltaAliadoActivity extends Formulario {

    private static final String NINGUNO = "Ninguno por ahora";

    @Override
    protected String titulo() {
        return "Alta de aliado";
    }

    @Override
    protected String subtitulo() {
        return "Registra una organización que apoya proyectos.";
    }

    @Override
    protected String tipo() {
        return "aliado";
    }

    @Override
    protected void campos(LinearLayout c) {
        Ui.CampoTexto nombre = Ui.campoTexto(this, "Nombre del aliado *", "", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, 1);
        c.addView(nombre.vista);
        Ui.CampoLista tipo = Ui.campoLista(this, "Tipo de aliado *", Repo.tiposAliado, "", "Elige…", null);
        c.addView(tipo.vista);
        Ui.CampoTexto correo = Ui.campoTexto(this, "Correo de contacto *", "", "Con este correo el aliado activará su cuenta.",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, 1);
        c.addView(correo.vista);
        List<String> proyectos = new ArrayList<>();
        proyectos.add(NINGUNO);
        proyectos.addAll(Repo.nombresProyectosActivos());
        Ui.CampoLista proyecto = Ui.campoLista(this, "Proyecto que apoyará (opcional)", proyectos, "", "Elige…", null);
        c.addView(proyecto.vista);
        c.addView(Ui.nota(this, "El aliado podrá sumar más proyectos desde su cuenta (máximo " + Limites.PROYECTOS_POR_ALIADO + ")."));

        c.addView(Ui.botonPrimario(this, "Registrar aliado", 0, () -> {
            String n = nombre.valor().trim();
            boolean repetido = false;
            for (Aliado a : Repo.aliados) {
                if (a.getNombre().equalsIgnoreCase(n)) repetido = true;
            }
            if (n.isEmpty() || tipo.valor().isEmpty() || vacio(correo.valor())) {
                mostrarAviso(FALTAN);
            } else if (repetido) {
                mostrarAviso(new Aviso("Aliado ya registrado", n + " ya existe en el sistema."));
            } else if (!correoValido(correo.valor())) {
                mostrarAviso(new Aviso("Correo no válido", "Escribe un correo válido."));
            } else if (Repo.correoEnUso(correo.valor())) {
                mostrarAviso(new Aviso("Correo ya registrado", "Ese correo ya pertenece a otra persona."));
            } else {
                Proyecto p = Repo.proyectoActivoPorNombre(proyecto.valor());
                Repo.agregarAliado(n, tipo.valor(), correo.valor().trim(), p != null ? p.getId() : null);
                exito();
            }
        }));
    }
}
