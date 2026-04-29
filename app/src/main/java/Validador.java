import java.time.LocalDate;
import java.time.Period;

/** Clase utilitaria centralizada para validar y normalizar entradas del sistema (usuarios, montos y servicios) antes de ejecutar la lógica de negocio. */
public class Validador {

    // Expresiones regulares reutilizables para validación de formato
    private static final String PATRON_NOMBRE = "^[A-Za-zÁÉÍÓÚáéíóúÑñ ]+$";
    private static final String PATRON_SOLO_DIGITOS = "^\\d+$";
    private static final String PATRON_EMAIL = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

    /** Exige un valor no nulo ni vacío y retorna la cadena normalizada (trim) para uso consistente. */
    public static String requerirNoVacio(String s, String campo) {
        if (s == null) throw new ExcepcionBase(campo + " inválido.");
        s = s.trim();
        if (s.isEmpty()) throw new ExcepcionBase(campo + " vacío.");
        return s;
    }

    /** Valida nombre/apellido como texto alfabético con espacios, usando el patrón definido por la aplicación. */
    public static void validarNombre(String n){
        n = requerirNoVacio(n, "Nombre");
        if(!n.matches(PATRON_NOMBRE))
            throw new ExcepcionBase("El nombre solo puede contener letras y espacios.");
    }

    /** Valida nombre/apellido como texto alfabético con espacios, usando el patrón definido por la aplicación. */
    public static void validarApellido(String a){
        a = requerirNoVacio(a, "Apellido");
        if(!a.matches(PATRON_NOMBRE))
            throw new ExcepcionBase("El apellido solo puede contener letras y espacios.");
    }

    /** Valida formato básico de email (control de entrada; no valida existencia real del correo). */
    public static void validarEmail(String e){
        e = requerirNoVacio(e, "Email");
        if(!e.matches(PATRON_EMAIL))
            throw new ExcepcionBase("Email inválido.");
    }

    /** Valida alias como identificador simple (sin espacios y con caracteres permitidos) para autenticación y búsqueda. */
    public static void validarAlias(String alias){
        alias = requerirNoVacio(alias, "Alias");
        if(alias.contains(" ")) throw new ExcepcionBase("Alias no debe contener espacios.");
        if(alias.length() < 3) throw new ExcepcionBase("Alias muy corto (mínimo 3 caracteres).");
        if(!alias.matches("^[A-Za-z0-9_]+$"))
            throw new ExcepcionBase("Alias solo puede contener letras, números o _.");
    }

    /** Valida y normaliza cédula a 10 dígitos eliminando separadores; retorna el valor sanitizado. */
    public static String validarCedula(String cedula) {
        cedula = requerirNoVacio(cedula, "Cédula");
        cedula = cedula.replaceAll("\\D", "");

        if (!cedula.matches("^\\d{10}$")) {
            throw new ExcepcionBase(
                    "Cédula inválida. Debe tener exactamente 10 dígitos numéricos."
            );
        }
        return cedula;
    }

    /** Valida teléfono aceptando únicamente los formatos definidos por la aplicación, con limpieza mínima de separadores. */
    public static void validarTelefono(String t){
        t = requerirNoVacio(t, "Teléfono").trim();
        t = t.replaceAll("[\\s\\-()]", "");

        if (t.matches("^\\d{10,15}$")) return;
        if (t.matches("^\\+593\\d{7,12}$")) return;

        throw new ExcepcionBase(
                "Teléfono inválido. Formatos permitidos: 593XXXXXXXX o +593XXXXXXXX"
        );
    }

    /** Valida contraseña con reglas mínimas de seguridad definidas por el sistema (longitud y presencia de dígito). */
    public static void validarContrasena(String c){
        c = requerirNoVacio(c, "Contraseña");
        if(c.contains(" ")) throw new ExcepcionBase("Contraseña no puede tener espacios.");
        if(c.length() < 5) throw new ExcepcionBase("Contraseña mínimo 5 caracteres.");
        if(!c.matches(".*\\d.*")) throw new ExcepcionBase("Contraseña debe incluir al menos 1 número.");
    }

    /** Verifica la mayoría de edad a partir de la fecha de nacimiento y la fecha actual del sistema. */
    public static void validarMayorDeEdad(LocalDate fechaNacimiento){
        if(fechaNacimiento == null) throw new ExcepcionBase("Fecha de nacimiento inválida.");
        int edad = Period.between(fechaNacimiento, LocalDate.now()).getYears();
        if(edad < 18) throw new ExcepcionBase("Debe ser mayor de 18 años.");
    }

    /** Valida montos evitando valores no finitos y aplicando límites definidos por política del sistema. */
    public static void validarMonto(double monto){
        if(Double.isNaN(monto) || Double.isInfinite(monto))
            throw new ExcepcionBase("Monto inválido.");
        if(monto <= 0) throw new ExcepcionBase("El monto debe ser mayor que 0.");
        if(monto > 1_000_000) throw new ExcepcionBase("Monto demasiado alto.");
    }

    /** Parsea monto desde texto, normalizando separador decimal y aplicando la validación de monto. */
    public static double parsearMonto(String texto){
        texto = requerirNoVacio(texto, "Monto");
        try{
            double m = Double.parseDouble(texto.replace(",", "."));
            validarMonto(m);
            return m;
        }catch(NumberFormatException e){
            throw new ExcepcionBase("Monto inválido, debe ser numérico.");
        }
    }

    /** Valida código de servicio como identificador operable (sin espacios, longitud mínima y con al menos un número). */
    public static void validarCodigoServicio(String codigo){
        codigo = requerirNoVacio(codigo, "Código");
        if(codigo.contains(" ")) throw new ExcepcionBase("El código no puede tener espacios.");
        if(!codigo.matches(".*\\d.*")) throw new ExcepcionBase("El código debe incluir al menos un número.");
        if(codigo.length() < 3) throw new ExcepcionBase("Código muy corto.");
    }

    /** Valida el nombre del servicio como texto no vacío con longitud mínima para presentación. */
    public static void validarNombreServicio(String nombre){
        nombre = requerirNoVacio(nombre, "Nombre del servicio");
        if(nombre.length() < 3) throw new ExcepcionBase("Nombre del servicio muy corto.");
    }

    /** Valida el valor del servicio reutilizando la política de montos para consistencia. */
    public static void validarValorServicio(double valor){
        validarMonto(valor);
    }
}
