import java.time.LocalDate;
import java.time.Period;
import java.util.List;

/**
 * Controlador principal para las operaciones del Usuario Final.
 * Orquesta la interacción entre la Interfaz de Usuario, los Datos (Repositorios)
 * y la Lógica de Negocio (Transacciones).
 */
public class ModoUsuario {

    // Dependencias inyectadas para persistencia y notificaciones.
    private final IUsuarioRepositorio usuarioRepo;
    private final ITransaccionRepositorio transRepo;
    private final IServicioRepositorio servicioRepo;
    private final Notificador notificador;

    public ModoUsuario(IUsuarioRepositorio u,
                       ITransaccionRepositorio t,
                       IServicioRepositorio s,
                       Notificador n) {
        this.usuarioRepo = u;
        this.transRepo = t;
        this.servicioRepo = s;
        this.notificador = n;
    }

    /**
     * Registra un nuevo usuario aplicando todas las reglas de validación y normalización.
     */
    public Usuario registrar(String nombre, String apellido, String cedula, String alias,
                             String email, String contrasena, LocalDate fechaNacimiento, String telefono) {

        // 1. Verificación de unicidad.
        if (usuarioRepo.buscarPorAlias(alias) != null) {
            throw new AliasDuplicadoException("Alias ya existe.");
        }

        // 2. Validaciones de formato (Delegadas a la clase Validador).
        Validador.validarAlias(alias);
        Validador.validarContrasena(contrasena);
        Validador.validarEmail(email);
        Validador.validarNombre(nombre);
        Validador.validarApellido(apellido);
        // Nota: validarCedula aquí verifica el algoritmo (dígito verificador),
        // pero normalizarCedula abajo asegura el formato de almacenamiento.
        Validador.validarCedula(cedula);

        // 3. Regla de negocio: Edad válida.
        validarFechaNacimiento(fechaNacimiento);

        // 4. Normalización de datos (Limpieza para consistencia en BD).
        String cedulaNorm = NormalizadorDatos.normalizarCedula(cedula);
        String telNorm = NormalizadorDatos.normalizarTelefonoEC(telefono);

        // 5. Validaciones post-normalización (Integridad estructural).
        if (cedulaNorm == null || !cedulaNorm.matches("^\\d{10}$")) {
            throw new ExcepcionBase("Cédula inválida. Debe tener 10 dígitos.");
        }
        if (telNorm == null || !telNorm.matches("^\\+593\\d{9}$")) {
            throw new ExcepcionBase("Teléfono inválido. Debe quedar como +593XXXXXXXXX.");
        }

        // 6. Persistencia y Notificación.
        Usuario u = new Usuario(nombre, apellido, cedulaNorm, alias, email, contrasena, fechaNacimiento, telNorm);
        usuarioRepo.guardar(u);
        notificador.notificar(u, "Bienvenido a la billetera virtual.");
        return u;
    }

    /**
     * Autentica al usuario.
     * Este método se reutiliza en casi todas las operaciones financieras para confirmar identidad.
     */
    public Usuario login(String alias, String contrasena) {
        Validador.validarAlias(alias);
        Validador.validarContrasena(contrasena);

        Usuario u = usuarioRepo.buscarPorAlias(alias);
        if (u == null) throw new UsuarioNoEncontradoException("No existe el usuario.");

        if (!u.validarContrasena(contrasena)) {
            throw new ExcepcionBase("Contraseña incorrecta.");
        }
        return u;
    }

    public String verMisDatos(String alias, String contrasena) {
        Usuario u = login(alias, contrasena);
        return UsuarioFormatter.lineaDetalle(u);
    }

    // --- OPERACIONES FINANCIERAS (Uso de Polimorfismo en Transacciones) ---

    public void depositar(String alias, String contrasena, double monto) {
        validarMontoPositivo(monto);
        Usuario u = login(alias, contrasena);

        // Crea la estrategia concreta 'Deposito'.
        Transaccion d = new Deposito(monto, alias, u.getCuenta());
        d.ejecutar(); // Modifica el saldo.
        transRepo.guardar(d); // Guarda el historial.
        notificador.notificar(u, "Depósito realizado.");
    }

    public void retirar(String alias, String contrasena, double monto) {
        validarMontoPositivo(monto);
        Usuario u = login(alias, contrasena);

        // Crea la estrategia concreta 'Retiro'.
        Transaccion r = new Retiro(monto, alias, u.getCuenta());
        r.ejecutar(); // Validará saldo suficiente internamente.
        transRepo.guardar(r);
        notificador.notificar(u, "Retiro realizado.");
    }

    public void transferir(String aliasOrigen, String contrasenaOrigen, String aliasDestino, double monto) {
        validarMontoPositivo(monto);

        // Regla de negocio: Evitar auto-transferencias.
        if (aliasOrigen != null && aliasDestino != null && aliasOrigen.equals(aliasDestino)) {
            throw new ExcepcionBase("No puedes transferirte a ti mismo.");
        }

        Usuario origen = login(aliasOrigen, contrasenaOrigen);

        // Verificación del destinatario.
        Usuario destino = usuarioRepo.buscarPorAlias(aliasDestino);
        if (destino == null) throw new UsuarioNoEncontradoException("No existe el usuario destino.");

        // Crea la estrategia 'Transferencia' que involucra dos cuentas.
        Transaccion t = new Transferencia(
                monto,
                aliasOrigen,
                origen.getCuenta(),
                destino.getCuenta(),
                destino.getAlias()
        );
        t.ejecutar(); // Resta de origen, suma a destino.
        transRepo.guardar(t);

        // Notificación dual.
        notificador.notificar(origen, "Transferencia enviada a " + destino.getAlias() + " por $" + monto);
        notificador.notificar(destino, "Transferencia recibida de " + origen.getAlias() + " por $" + monto);
    }

    public void pagarServicio(String alias, String contrasena, String codigoServicio) {
        Usuario u = login(alias, contrasena);
        Validador.validarCodigoServicio(codigoServicio);

        Servicio s = servicioRepo.buscarPorCodigo(codigoServicio);
        if (s == null) throw new ExcepcionBase("Servicio no encontrado.");

        if (s.getValor() <= 0) throw new ExcepcionBase("Servicio inválido.");

        // Crea la estrategia 'PagoServicio'.
        Transaccion p = new PagoServicio(s.getValor(), alias, u.getCuenta(), s);
        p.ejecutar();
        transRepo.guardar(p);

        notificador.notificar(u, "Pago de servicio: " + s.getNombre() + " por $" + s.getValor());
    }

    // --- CONSULTAS ---

    public double saldo(String alias, String contrasena) {
        // Requiere login para ver el saldo (seguridad).
        return login(alias, contrasena).getCuenta().getSaldo();
    }

    public List<Servicio> listarServicios() {
        return servicioRepo.listarTodos();
    }

    public List<Transaccion> historial(String alias, String contrasena) {
        login(alias, contrasena);
        // Filtra el repo global buscando solo las del alias.
        return transRepo.listarPorAlias(alias);
    }

    // --- VALIDACIONES INTERNAS ---

    private void validarMontoPositivo(double monto) {
        if (monto <= 0) throw new ExcepcionBase("Monto inválido. Debe ser mayor a 0.");
    }

    private void validarFechaNacimiento(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) throw new ExcepcionBase("Fecha de nacimiento inválida.");

        // No permitir viajeros del tiempo (fecha futura).
        if (fechaNacimiento.isAfter(LocalDate.now())) throw new ExcepcionBase("Fecha de nacimiento inválida.");

        // Cálculo de edad usando java.time.Period.
        int edad = Period.between(fechaNacimiento, LocalDate.now()).getYears();

        // Regla: Rango de edad lógica.
        if (edad < 0 || edad > 120) throw new ExcepcionBase("Fecha de nacimiento inválida.");
    }
}