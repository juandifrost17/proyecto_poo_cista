import javafx.application.Application;
import javafx.stage.Stage;

// Clase principal que hereda de Application para arrancar el ciclo de vida de JavaFX.
public class FxApp extends Application {

    @Override
    public void start(Stage stage){
        // 1. Configuración de Infraestructura (Capa de Datos).
        // Se instancian las implementaciones concretas.
        // Usuarios y Servicios usan persistencia en disco (Serializable).
        IUsuarioRepositorio userRepo = new RepositorioUsuariosSerializable();
        IServicioRepositorio servRepo = new RepositorioServiciosSerializable();

        // Transacciones se mantienen en memoria (volátiles) para esta configuración.
        ITransaccionRepositorio txRepo = new RepositorioTransaccionMemoria();

        // Notificador por consola (System.out).
        Notificador notificador = new NotificadorConsola();

        // 2. Inyección de Dependencias (Wiring).
        // Se crea el contenedor único que comparte estas instancias con toda la app.
        AppContext ctx = new AppContext(userRepo, servRepo, txRepo, notificador);

        // 3. Inicialización de la Interfaz (Vista).
        // El Navigator toma el control del Stage (ventana principal) y recibe el contexto.
        Navigator nav = new Navigator(stage, ctx);

        // 4. Muestra la pantalla inicial (Landing Page / Login).
        nav.showLanding();
    }

    // Método main estándar de Java.
    // Llama a launch(), el cual inicia el hilo de la UI de JavaFX y llama a start().
    public static void main(String[] args){
        launch(args);
    }
}