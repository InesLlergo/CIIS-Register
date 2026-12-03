package mx.upaep.ciisregistry.data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Utilidades de fechas en español. */
public final class Fechas {
    public static final Locale ES = new Locale("es", "MX");

    private Fechas() {
    }

    /** Ej. "15 feb 2026". */
    public static String corta(LocalDate d) {
        return d.format(DateTimeFormatter.ofPattern("d MMM yyyy", ES)).replace(".", "");
    }

    /** Ej. "Martes 15 feb 2026". */
    public static String larga(LocalDate d) {
        String s = d.format(DateTimeFormatter.ofPattern("EEEE d MMM yyyy", ES)).replace(".", "");
        return mayusculaInicial(s);
    }

    public static boolean horaValida(String h) {
        try {
            LocalTime.parse(h);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static String mayusculaInicial(String s) {
        if (s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase(ES) + s.substring(1);
    }
}
