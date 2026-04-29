/** Objeto de sesión que encapsula las credenciales mínimas del usuario autenticado para autorizar operaciones durante la navegación. */
public class UserSession {

    // Datos necesarios para identificar y autenticar la sesión activa
    private final String alias;
    private final String contrasena;

    /** Inicializa una sesión de usuario con las credenciales requeridas por la capa de aplicación. */
    public UserSession(String alias, String contrasena) {
        this.alias = alias;
        this.contrasena = contrasena;
    }

    /** Retorna el alias del usuario autenticado. */
    public String getAlias() {
        return alias;
    }

    /** Retorna la contraseña asociada a la sesión activa. */
    public String getContrasena() {
        return contrasena;
    }
}
