public final class NormalizadorDatos {

    /** Clase utilitaria sin estado para estandarizar datos de identificación y contacto,
     *  evitando duplicación de lógica y facilitando consistencia en toda la aplicación (SRP). */
    private NormalizadorDatos(){}

    /** Normaliza una cédula a exactamente 10 dígitos, eliminando caracteres no numéricos,
     *  corrigiendo artefactos de origen (ej. “.0” de Excel) y rellenando con ceros a la izquierda. */
    public static String normalizarCedula(String raw) {
        if (raw == null) return null;
        String s = raw.trim().replaceAll("\\s+", "");
        if (s.endsWith(".0")) s = s.substring(0, s.length() - 2);
        s = s.replaceAll("\\D", "");

        if (s.length() > 10) s = s.substring(s.length() - 10);
        return String.format("%10s", s).replace(' ', '0');
    }

    /** Normaliza teléfonos de Ecuador al formato internacional “+593…”, limpiando separadores,
     *  corrigiendo entradas locales (0XXXXXXXXX) y preservando compatibilidad con datos importados. */
    public static String normalizarTelefonoEC(String raw) {
        if (raw == null) return null;
        String s = raw.trim().replaceAll("\\s+", "");

        if (s.endsWith(".0")) s = s.substring(0, s.length() - 2);
        boolean teniaPlus = s.startsWith("+");
        s = s.replaceAll("[^0-9]", "");

        if (s.startsWith("593")) {
            // ya está en formato país
        } else if (s.startsWith("0") && s.length() == 10) {
            s = "593" + s.substring(1);
        } else if (s.length() == 9) {
            s = "593" + s;
        } else if (teniaPlus && s.startsWith("593")) {
            // caso equivalente con '+'
        }
        return "+" + s;
    }
}
