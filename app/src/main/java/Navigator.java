import javafx.scene.Scene;
import javafx.stage.Stage;

/** Componente de navegación que centraliza el cambio de pantallas y la configuración de la escena, sin ejecutar lógica de dominio. */
public class Navigator {
    private final Stage stage;
    private final AppContext ctx;
    private final Scene scene;

    /** Inicializa el navegador con una única Scene reutilizable y aplica la hoja de estilos global (CSS). */
    public Navigator(Stage stage, AppContext ctx) {
        this.stage = stage;
        this.ctx = ctx;
        this.scene = new Scene(new javafx.scene.layout.StackPane(), 980, 620);
        String css = Navigator.class.getResource(Assets.CSS).toExternalForm();
        this.scene.getStylesheets().add(css);
    }

    /** Muestra la pantalla inicial y asegura que el Stage esté visible; punto de entrada de la UI. */
    public void showLanding(){
        stage.setTitle("Cista");
        LandingView v = new LandingView(ctx, this);
        scene.setRoot(v);
        stage.setScene(scene);
        stage.show();
    }

    /** Enruta a registro; reutiliza la misma Scene para evitar recreación innecesaria de recursos. */
    public void showRegister(){
        stage.setTitle("Cista • Registro");
        RegisterView v = new RegisterView(ctx, this);
        scene.setRoot(v);
    }

    /** Enruta a inicio de sesión; la autenticación/validación se delega a la capa de aplicación. */
    public void showLogin(){
        stage.setTitle("Cista • Iniciar sesión");
        LoginView v = new LoginView(ctx, this);
        scene.setRoot(v);
    }

    /** Enruta al “shell” de usuario autenticado, transportando el contexto mínimo de sesión. */
    public void showUserShell(UserSession session){
        stage.setTitle("Cista • Usuario");
        UserShellView v = new UserShellView(ctx, this, session);
        scene.setRoot(v);
    }

    /** Enruta al “shell” administrativo; separa claramente flujos de usuario y administrador. */
    public void showAdminShell(){
        stage.setTitle("Cista • Admin");
        AdminShellView v = new AdminShellView(ctx, this);
        scene.setRoot(v);
    }
}
