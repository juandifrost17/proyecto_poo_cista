import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;

// Vista inicial de la aplicación.
// Hereda de BorderPane para gestionar el layout general.
public class LandingView extends BorderPane {

    public LandingView(AppContext ctx, Navigator nav){
        setPadding(new Insets(24));

        // --- SECCIÓN IZQUIERDA: Branding ---
        // Carga el logo en tamaño grande (520px) para impacto visual.
        ImageView logo = UiUtil.tryLoadLogo(Assets.LOGO_FULL, 520);
        if (logo != null) {
            logo.setEffect(null); // Se asegura de que no tenga efectos heredados no deseados.
        }

        VBox left = new VBox();
        left.setAlignment(Pos.CENTER_LEFT); // Alineación vertical centrada.
        left.setPadding(new Insets(10, 18, 10, 10));
        if (logo != null) left.getChildren().add(logo);

        // --- SECCIÓN DERECHA: Controles ---

        // Título de bienvenida grande.
        Label welcome = new Label("Bienvenido");
        welcome.getStyleClass().add("cista-title"); // Clase CSS base.
        // Sobreescritura de estilos inline para tamaño específico en esta vista.
        welcome.setStyle(
                "-fx-font-size: 38px;" +
                        "-fx-font-weight: 800;"
        );
        welcome.setAlignment(Pos.CENTER);
        welcome.setMaxWidth(Double.MAX_VALUE);

        // Botones de acción principales (Call to Action).
        Button btnRegister = UiUtil.primary("Registrarse");
        Button btnLogin    = UiUtil.secondary("Iniciar sesión");
        Button btnExit     = UiUtil.secondary("Salir");

        // Configuración de navegación.
        btnRegister.setOnAction(e -> nav.showRegister());
        btnLogin.setOnAction(e -> nav.showLogin());
        btnExit.setOnAction(e -> System.exit(0)); // Cierra la JVM completamente.

        // --- Estilizado Específico para Landing ---
        // Se hacen los botones más grandes de lo normal para llamar la atención.
        btnRegister.setMinHeight(56);
        btnLogin.setMinHeight(56);
        btnRegister.setStyle(btnRegister.getStyle() + "-fx-font-size: 18px;");

        // Estilo personalizado para el botón de Login (Amarillo/Dorado con texto oscuro).
        btnLogin.setStyle(
                "-fx-background-color: #E0A106;" +
                        "-fx-text-fill: #4A0E0CFF;" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: 700;"
        );
        btnLogin.setEffect(null); // Diseño plano.

        // Sombra (DropShadow) SOLO en el botón de Registrarse para resaltarlo como acción principal.
        btnRegister.setEffect(
                new DropShadow(16, 0, 7, Color.rgb(0, 0, 0, 0.35))
        );

        // --- Construcción del Layout Derecho ---
        VBox right = new VBox(22);
        right.setAlignment(Pos.CENTER_LEFT);
        right.setPadding(new Insets(24, 10, 24, 24));
        right.setMaxWidth(460); // Limita el ancho para que no se estire demasiado en pantallas grandes.

        // Bloque superior que agrupa Título + Botones principales.
        VBox topBlock = new VBox(18);
        topBlock.setAlignment(Pos.TOP_LEFT);
        btnRegister.setMaxWidth(Double.MAX_VALUE); // Botones ocupan todo el ancho disponible del contenedor.
        btnLogin.setMaxWidth(Double.MAX_VALUE);

        topBlock.getChildren().addAll(welcome, btnRegister, btnLogin);

        // Spacers: Regiones vacías que crecen (Priority.ALWAYS) para empujar contenido.
        // topSpacer y middleSpacer se usan para centrar verticalmente el bloque de botones,
        // pero empujando el botón de salir hacia el fondo.
        Region topSpacer = new Region();
        Region middleSpacer = new Region();
        VBox.setVgrow(topSpacer, Priority.ALWAYS);
        VBox.setVgrow(middleSpacer, Priority.ALWAYS);

        // Contenedor para el botón Salir (alineado a la derecha abajo).
        HBox bottom = new HBox(btnExit);
        bottom.setAlignment(Pos.BOTTOM_RIGHT);

        // Estilo discreto para el botón de salir (Vino oscuro sobre fondo).
        btnExit.setStyle(
                "-fx-background-color: #4a1212;" +
                        "-fx-text-fill: #ffc543;" +
                        "-fx-font-size: 17px;" +
                        "-fx-font-weight: 700;"
        );
        btnExit.setEffect(null);
        btnExit.setMinHeight(44);
        btnExit.setMinWidth(140);

        // Ensamblaje de la columna derecha.
        right.getChildren().addAll(topSpacer, topBlock, middleSpacer, bottom);

        // --- Layout General (Raíz) ---
        // HBox que contiene Izquierda (Logo) y Derecha (Controles).
        HBox root = new HBox(32, left, right);
        root.setAlignment(Pos.CENTER);

        // Ambas mitades crecen para ocupar la ventana.
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);

        setCenter(root);
    }
}