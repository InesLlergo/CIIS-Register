package mx.upaep.ciisregistry.ui.aliado;

import android.os.Bundle;
import android.widget.LinearLayout;

import java.util.List;

import mx.upaep.ciisregistry.R;
import mx.upaep.ciisregistry.data.Aliado;
import mx.upaep.ciisregistry.data.Limites;
import mx.upaep.ciisregistry.data.Proyecto;
import mx.upaep.ciisregistry.data.Repo;
import mx.upaep.ciisregistry.ui.comun.Aviso;
import mx.upaep.ciisregistry.ui.comun.Colores;
import mx.upaep.ciisregistry.ui.comun.ExitoActivity;
import mx.upaep.ciisregistry.ui.comun.Pantalla;
import mx.upaep.ciisregistry.ui.comun.ProyectoDetalleActivity;
import mx.upaep.ciisregistry.ui.comun.Ui;

/** SesiónAliado / AliadoProyectos / AliadoApoyos: página del aliado con 3 pestañas. */
public class AliadoActivity extends Pantalla {

    @Override
    protected void crear(Bundle savedInstanceState) {
        usarPantallaSesion("aliado", new String[]{"General", "Proyectos", "Apoyos"});
    }

    @Override
    protected boolean reconstruirAlVolver() {
        return true;
    }

    @Override
    protected void construir(LinearLayout c) {
        switch (pestana) {
            case 0:
                general(c);
                break;
            case 1:
                proyectos(c);
                break;
            default:
                apoyos(c);
        }
    }

    private void general(LinearLayout c) {
        Aliado a = Repo.getAliado();
        List<Proyecto> mios = Repo.proyectosDe(a);
        int suma = 0, estudiantes = 0, beneficiarios = 0;
        for (Proyecto p : mios) {
            suma += p.getAvance();
            estudiantes += Repo.integrantes(p).size();
            beneficiarios += p.getBeneficiarios();
        }
        int promedio = mios.isEmpty() ? 0 : suma / mios.size();

        LinearLayout t = Ui.tarjeta(this);
        t.addView(Ui.itemLista(this, a.getNombre(), "Tipo de aliado: " + a.getTipo(), R.drawable.ic_grupo, Colores.AZUL, null, null));
        t.addView(Ui.filaDato(this, "Correo de contacto", a.getCorreo()));
        c.addView(t);

        c.addView(Ui.filaDeDos(this,
                Ui.tarjetaDato(this, String.valueOf(mios.size()), "Proyectos que apoyas", Colores.ROJO),
                Ui.tarjetaDato(this, promedio + "%", "Avance promedio", Colores.TEXTO)));
        c.addView(Ui.filaDeDos(this,
                Ui.tarjetaDato(this, String.valueOf(estudiantes), "Estudiantes en tus proyectos", Colores.TEXTO),
                Ui.tarjetaDato(this, String.valueOf(beneficiarios), "Beneficiarios esperados", Colores.TEXTO)));
        c.addView(Ui.botonPrimario(this, "Ver proyectos que apoyas", 0, () -> cambiarPestana(1)));
        c.addView(Ui.botonSecundario(this, "Apoyar un proyecto nuevo", 0, () -> cambiarPestana(2)));
    }

    private void proyectos(LinearLayout c) {
        List<Proyecto> mios = Repo.proyectosDe(Repo.getAliado());
        c.addView(Ui.encabezado(this, "Proyectos que apoyas", "Toca un proyecto para ver su avance.", null, null));
        if (mios.isEmpty()) c.addView(Ui.textoSuave(this, "Todavía no apoyas proyectos."));
        for (Proyecto p : mios) {
            c.addView(Ui.tarjetaProyecto(this, p, () -> ProyectoDetalleActivity.abrir(this, p.getId(), false), null));
        }
    }

    private void apoyos(LinearLayout c) {
        Aliado a = Repo.getAliado();
        int max = Limites.PROYECTOS_POR_ALIADO;
        c.addView(Ui.encabezado(this, "Proyectos que buscan apoyo", "Elige un proyecto para apoyarlo como aliado.", null, null));
        List<Proyecto> lista = Repo.proyectosQueBuscanApoyo(a);
        if (lista.isEmpty()) c.addView(Ui.textoSuave(this, "Ya apoyas todos los proyectos activos. ¡Gracias!"));
        for (Proyecto p : lista) {
            LinearLayout apoyar = Ui.botonPrimario(this, "Apoyar este proyecto", 0, () -> {
                if (a.apoya(p.getId())) {
                    mostrarAviso(new Aviso("Ya apoyas este proyecto", "Este proyecto ya está en tu lista de proyectos."));
                } else if (a.getProyectos().size() >= max) {
                    mostrarAviso(new Aviso("Límite de " + max + " proyectos",
                            "Este aliado ya apoya " + max + " proyectos, el máximo permitido."));
                } else {
                    a.getProyectos().add(p.getId());
                    Repo.guardar();
                    ExitoActivity.abrir(this, ExitoActivity.APOYO, null);
                }
            });
            c.addView(Ui.tarjetaProyecto(this, p, null, apoyar));
        }
        c.addView(Ui.nota(this, "Un aliado puede apoyar hasta " + max + " proyectos a la vez."));
    }
}
