import java.time.LocalDate;

/** Utilidad de presentación responsable de formatear la información de un usuario para su visualización, sin modificar ni validar el modelo de dominio. */
public final class UsuarioFormatter {

    /** Constructor privado para impedir instanciación; la clase se utiliza únicamente de forma estática. */
    private UsuarioFormatter(){}

    /** Formato de salida utilizado en vistas administrativas (listado general de usuarios). */
    public static String lineaAdmin(Usuario u) {
        return base(u);
    }

    /** Formato de salida utilizado cuando el usuario visualiza sus propios datos. */
    public static String lineaDetalle(Usuario u) {
        return base(u);
    }

    /** Lógica centralizada de formateo para evitar duplicación y mantener una única fuente de presentación. */
    private static String base(Usuario u) {
        String nombre = safe(u.getNombre());
        String apellido = safe(u.getApellido());

        String cedula = safe(u.getCedula());
        cedula = cedula.isBlank() ? "N/A" : NormalizadorDatos.normalizarCedula(cedula);

        String alias = safe(u.getAlias());
        String email = safe(u.getEmail());

        String tel = safe(u.getTelefono());
        tel = tel.isBlank() ? "N/A" : NormalizadorDatos.normalizarTelefonoEC(tel);

        LocalDate fn = u.getFechaNacimiento();
        String fecha = (fn == null) ? "N/A" : fn.toString();

        return nombre + " - " + apellido
                + " - Cédula: " + cedula
                + " - " + alias
                + " - " + email
                + " - Tel: " + tel
                + " - Nac: " + fecha;
    }

    /** Retorna una cadena segura para evitar valores nulos durante el formateo. */
    private static String safe(String s){
        return (s == null) ? "" : s;
    }
}
