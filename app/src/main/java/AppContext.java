import java.util.Objects;

/** * Contexto de la Aplicación (Composition Root).
 * Centraliza las dependencias compartidas del sistema.
 * Garantiza que exista una única instancia de los repositorios y servicios (Singleton implícito)
 * para que todas las pantallas accedan a los mismos datos en memoria.
 */
public class AppContext {

    // --- Referencias a la Capa de Datos (Repositorios) ---
    public final IUsuarioRepositorio userRepo;
    public final IServicioRepositorio serviceRepo;
    public final ITransaccionRepositorio txRepo;

    // --- Servicios de Infraestructura ---
    public final Notificador notificador;

    // --- Fachadas de Lógica de Negocio ---
    // Estas clases contienen las reglas del juego (transferir, pagar, crear usuario).
    public final ModoUsuario modoUsuario;
    public final ModoAdmin modoAdmin;

    // Constructor: Recibe las implementaciones concretas de los repositorios y configura la app.
    public AppContext(IUsuarioRepositorio userRepo,
                      IServicioRepositorio serviceRepo,
                      ITransaccionRepositorio txRepo,
                      Notificador notificador) {

        // Validación "Fail-fast": Si falta una dependencia crítica, la app falla al arrancar
        // en lugar de lanzar NullPointerException más adelante.
        this.userRepo = Objects.requireNonNull(userRepo);
        this.serviceRepo = Objects.requireNonNull(serviceRepo);
        this.txRepo = Objects.requireNonNull(txRepo);
        this.notificador = Objects.requireNonNull(notificador);

        // Inyección de Dependencias (Wiring):
        // Conectamos los repositorios y el notificador dentro de la lógica de usuario.
        this.modoUsuario = new ModoUsuario(userRepo, txRepo, serviceRepo, notificador);

        // Configuración de la lógica de Administrador.
        // Aquí se decide qué implementación de importación de Excel usar.
        // Se instancia 'ImportadorExcelBilletera' (que usa Apache POI) y se inyecta en ModoAdmin.
        IImportadorExcel importadorExcel = new ImportadorExcelBilletera(userRepo, serviceRepo);
        this.modoAdmin = new ModoAdmin(userRepo, serviceRepo, txRepo, importadorExcel);
    }
}