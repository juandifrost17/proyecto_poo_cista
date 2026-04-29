import java.io.Serializable;
import java.time.LocalDate;

/** Entidad de dominio que representa a un usuario del sistema, asegurando invariantes mediante validación en su creación y permitiendo serialización para persistencia. */
public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    // Atributos inmutables que definen la identidad y datos principales del usuario
    private final String nombre;
    private final String apellido;
    private final String cedula;
    private final String alias;
    private final String email;
    private final String contrasena;
    private final LocalDate fechaNacimiento;
    private final String telefono;
    private final CuentaBilletera cuenta;

    /** Construye un usuario válido aplicando validaciones de formato y coherencia antes de inicializar el estado interno. */
    public Usuario(String nombre, String apellido, String cedula, String alias,
                   String email, String contrasena, LocalDate fechaNacimiento, String telefono) {

        Validador.validarNombre(nombre);
        Validador.validarApellido(apellido);
        Validador.validarCedula(cedula);
        Validador.validarAlias(alias);
        Validador.validarEmail(email);
        Validador.validarContrasena(contrasena);
        Validador.validarMayorDeEdad(fechaNacimiento);
        Validador.validarTelefono(telefono);

        this.nombre = nombre.trim();
        this.apellido = apellido.trim();
        this.cedula = cedula.trim();
        this.alias = alias.trim();
        this.email = email.trim();
        this.contrasena = contrasena;
        this.fechaNacimiento = fechaNacimiento;
        this.telefono = telefono.trim();
        this.cuenta = new CuentaBilletera();
    }

    // Métodos de acceso para exponer el estado de forma controlada
    public String getNombre(){ return nombre; }
    public String getApellido(){ return apellido; }
    public String getCedula(){ return cedula; }
    public String getAlias(){ return alias; }
    public String getEmail(){ return email; }
    public String getContrasena(){ return contrasena; }
    public LocalDate getFechaNacimiento(){ return fechaNacimiento; }
    public String getTelefono(){ return telefono; }
    public CuentaBilletera getCuenta(){ return cuenta; }

    /** Verifica una contraseña candidata manteniendo separada la validación del control de igualdad. */
    public boolean validarContrasena(String candidata){
        Validador.validarContrasena(candidata);
        return this.contrasena.equals(candidata);
    }
}
