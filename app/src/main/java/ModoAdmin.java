import java.time.LocalDate;
import java.util.List;

/**
 * Controlador de Lógica de Negocio para el perfil de Administrador.
 * Centraliza todas las operaciones que un admin puede realizar:
 * ABM de usuarios/servicios, reportes y cargas masivas.
 */
public class ModoAdmin {

    // Inyección de dependencias: El controlador no sabe si los datos
    // están en memoria, archivos o SQL. Solo usa las interfaces.
    private final IUsuarioRepositorio usuarioRepo;
    private final IServicioRepositorio servicioRepo;
    private final ITransaccionRepositorio transRepo;
    private final IImportadorExcel importadorExcel;

    public ModoAdmin(IUsuarioRepositorio u,
                     IServicioRepositorio s,
                     ITransaccionRepositorio t,
                     IImportadorExcel importadorExcel) {
        this.usuarioRepo = u;
        this.servicioRepo = s;
        this.transRepo = t;
        this.importadorExcel = importadorExcel;
    }

    /**
     * Crea un nuevo usuario manualmente con validaciones estrictas.
     * Aplica normalización de datos (Cédula y Teléfono) antes de guardar.
     */
    public void crearUsuario(String nombre, String apellido, String cedula, String alias,
                             String email, String contrasena, LocalDate fechaNacimiento, String telefono) {

        // 1. Regla de Negocio: Unicidad del Alias.
        if (usuarioRepo.buscarPorAlias(alias) != null)
            throw new AliasDuplicadoException("Alias duplicado.");

        // 2. Normalización: Limpieza de caracteres y estandarización.
        // Se delega a una clase utilitaria para no ensuciar este controlador.
        String cedulaNorm = NormalizadorDatos.normalizarCedula(cedula);
        String telNorm = NormalizadorDatos.normalizarTelefonoEC(telefono);

        // 3. Validación de Formato Final (Regex).
        // Cédula: debe tener exactamente 10 dígitos numéricos.
        if (cedulaNorm == null || !cedulaNorm.matches("^\\d{10}$"))
            throw new ExcepcionBase("Cédula inválida. Debe tener 10 dígitos.");

        // Teléfono: debe cumplir el estándar internacional (+593xxxxxxxxx).
        if (telNorm == null || !telNorm.matches("^\\+593\\d{9}$"))
            throw new ExcepcionBase("Teléfono inválido. Debe quedar como +593XXXXXXXXX.");

        // 4. Persistencia.
        Usuario u = new Usuario(nombre, apellido, cedulaNorm, alias, email, contrasena, fechaNacimiento, telNorm);
        usuarioRepo.guardar(u);
    }

    /**
     * Registra un nuevo servicio pagable en el sistema.
     */
    public void crearServicio(String codigo, String nombre, double valor) {
        // Regla: No puede haber dos servicios con el mismo código (ej. LUZ001).
        if (servicioRepo.buscarPorCodigo(codigo) != null)
            throw new ExcepcionBase("Código duplicado.");

        Servicio s = new Servicio(codigo, nombre, valor);
        servicioRepo.guardar(s);
    }

    /**
     * Ejecuta la carga masiva de datos desde un archivo Excel.
     * Delega la complejidad técnica a la interfaz IImportadorExcel.
     */
    public ResultadoImportacion cargarDesdeExcel(String rutaExcel) {
        return importadorExcel.importar(rutaExcel);
    }

    // --- Métodos de Lectura para Reportes ---

    public List<Usuario> listarUsuarios() {
        return usuarioRepo.listarTodos();
    }

    public List<Servicio> listarServicios() {
        return servicioRepo.listarTodos();
    }

    public List<Transaccion> listarTransacciones() {
        // El admin puede ver el historial global de toda la billetera ("Log de Auditoría").
        return transRepo.listarTodas();
    }
}