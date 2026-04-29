import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

// Vista Maestra para el Administrador.
// Mantiene los elementos fijos (Menú, Cabecera) y rota el contenido central.
public class AdminShellView extends BorderPane {

    private final AppContext ctx;
    private final Navigator nav;

    // Contenedor donde se montarán las pantallas (Usuarios, Servicios, Historial).
    private final StackPane content = new StackPane();

    public AdminShellView(AppContext ctx, Navigator nav){
        this.ctx = ctx;
        this.nav = nav;

        // Tema visual: Fondo color Vino Oscuro (Identidad corporativa Admin).
        setStyle("-fx-background-color: #6B1A16;");

        // Construcción del Layout
        setTop(buildTopBar());
        setLeft(buildSideMenu());
        setCenter(content);

        // Pantalla por defecto al iniciar sesión.
        showUsers();
    }

    // Construye la barra superior (Header).
    private Node buildTopBar(){
        // Izquierda: LOGO (Reutiliza el asset V4).
        ImageView logo = UiUtil.tryLoadLogo(Assets.LOGO_V4, 120);
        if (logo != null) logo.setEffect(null);

        // Etiqueta de rol (Texto dorado suave).
        Label who = new Label("Administrador");
        who.getStyleClass().add("muted");
        who.setStyle("-fx-text-fill: #FFD97A;");

        // Botón cerrar sesión con estilo redondeado y colores de marca.
        Button logout = new Button("Cerrar sesión");
        logout.setOnAction(e -> nav.showLanding());
        logout.setStyle(
                "-fx-background-color: #4a1212;" +
                        "-fx-text-fill: #ffc543;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-radius: 14;"
        );
        logout.setEffect(null); // Diseño plano (Flat).
        logout.setMinHeight(40);

        HBox right = new HBox(12, who, logout);
        right.setAlignment(Pos.CENTER_RIGHT);

        // Contenedor del header con borde inferior dorado sutil.
        BorderPane top = new BorderPane();
        top.setPadding(new Insets(12, 16, 12, 16));
        top.setStyle(
                "-fx-background-color: #6B1A16;" +
                        "-fx-border-color: rgba(255, 197, 67, 0.25);" +
                        "-fx-border-width: 0 0 1 0;"
        );

        if (logo != null) top.setLeft(logo);
        top.setRight(right);

        BorderPane.setAlignment(logo, Pos.CENTER_LEFT);
        BorderPane.setAlignment(right, Pos.CENTER_RIGHT);
        return top;
    }

    // Construye el menú lateral izquierdo.
    private Node buildSideMenu(){
        VBox menu = new VBox(6);
        menu.setPadding(new Insets(12));
        menu.setPrefWidth(210);

        // Estilo: Fondo ligeramente más claro que el shell, con borde derecho.
        menu.setStyle(
                "-fx-background-color: #4A1212;" +
                        "-fx-border-color: rgba(255, 197, 67, 0.25);" +
                        "-fx-border-width: 0 1 0 0;"
        );

        // Creación de botones de navegación.
        Button bUsers     = navBtn("Usuarios", this::showUsers);
        Button bServices  = navBtn("Servicios", this::showServices);
        Button bHistory   = navBtn("Historial global", this::showHistory);

        menu.getChildren().addAll(bUsers, bServices, bHistory);
        return menu;
    }

    // Helper para crear botones de navegación con estilos Hover (MouseOver).
    private Button navBtn(String text, Runnable action){
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE); // Ocupar todo el ancho del menú.
        b.setMinHeight(40);
        b.setOnAction(e -> action.run());

        // Estilo base: Transparente con texto dorado.
        String baseStyle = "-fx-background-color: transparent;" +
                "-fx-text-fill: #FFD97A;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: 700;" +
                "-fx-alignment: CENTER_LEFT;" +
                "-fx-padding: 10 12 10 12;" +
                "-fx-background-radius: 12;";

        // Estilo Hover: Fondo dorado semitransparente.
        String hoverStyle = "-fx-background-color: rgba(255, 197, 67, 0.14);" +
                "-fx-text-fill: #FFD97A;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: 700;" +
                "-fx-alignment: CENTER_LEFT;" +
                "-fx-padding: 10 12 10 12;" +
                "-fx-background-radius: 12;";

        b.setStyle(baseStyle);

        // Listeners para el efecto visual al pasar el mouse.
        b.setOnMouseEntered(e -> b.setStyle(hoverStyle));
        b.setOnMouseExited(e -> b.setStyle(baseStyle));

        return b;
    }

    // Lógica de Router interno: Limpia el centro e inyecta la nueva vista.
    private void setContent(Node node){
        content.getChildren().setAll(node);
        BorderPane.setMargin(content, new Insets(16)); // Margen para que no pegue a los bordes.

        // El fondo es transparente para dejar ver el color Vino del Shell,
        // pero las "cards" internas (AdminUsersPane, etc.) tendrán su propio fondo Crema.
        content.setStyle("-fx-background-color: transparent;");
    }

    // Métodos de navegación (Controladores de vista).
    private void showUsers(){ setContent(new AdminUsersPane(ctx)); }
    private void showServices(){ setContent(new AdminServicesPane(ctx)); }
    private void showHistory(){ setContent(new AdminHistoryPane(ctx)); }
}