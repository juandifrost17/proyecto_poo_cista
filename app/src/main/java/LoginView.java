import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

// Vista de Inicio de Sesión (Autenticación).
// Permite el ingreso tanto de Usuarios finales como del Administrador.
public class LoginView extends BorderPane {

    // Contraseña maestra para el modo administrador.
    // En un sistema real, esto debería estar hasheado en base de datos o variables de entorno.
    private static final String ADMIN_PASSWORD = "Cubafrost37";

    public LoginView(AppContext ctx, Navigator nav){
        setPadding(new Insets(24));

        // ===== Layout general: Izquierda (Formularios) / Derecha (Logo) =====
        VBox left = buildLeftBlock(ctx, nav);
        VBox right = buildRightLogo();

        HBox root = new HBox(32, left, right);
        root.setAlignment(Pos.CENTER);

        // Distribución equitativa del espacio.
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);

        setCenter(root);

        // --- Botón "Volver" (Navegación hacia atrás) ---
        // Permite regresar a la Landing Page si el usuario entró por error.
        Button back = new Button("Volver");
        back.setOnAction(e -> nav.showLanding());

        // Estilizado manual para coincidir con el tema (Vino/Dorado).
        back.setStyle(
                "-fx-background-color: #4a1212;" +
                        "-fx-text-fill: #ffc543;" +
                        "-fx-font-size: 17px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-radius: 14;"
        );

        back.setEffect(null); // Flat design.
        back.setMinHeight(44);
        back.setMinWidth(140);

        // Posicionamiento en la esquina inferior izquierda.
        BorderPane.setMargin(back, new Insets(8, 0, 0, 0));
        setBottom(new HBox(back));
        BorderPane.setAlignment(getBottom(), Pos.BOTTOM_LEFT);
    }

    // Construye el panel izquierdo que contiene las tarjetas de login.
    private VBox buildLeftBlock(AppContext ctx, Navigator nav){
        VBox userCard = buildUserCard(ctx, nav);
        VBox adminCard = buildAdminCard(nav);

        // Apila las tarjetas verticalmente con separación.
        VBox cards = new VBox(16, userCard, adminCard);
        cards.setAlignment(Pos.CENTER_LEFT);
        cards.setMaxWidth(560);

        // Contenedor principal izquierdo con espaciadores para centrado vertical.
        VBox left = new VBox(22);
        left.setAlignment(Pos.CENTER_LEFT);
        left.setPadding(new Insets(24, 10, 24, 24));

        Region topSpacer = new Region();
        Region midSpacer = new Region();
        VBox.setVgrow(topSpacer, Priority.ALWAYS);
        VBox.setVgrow(midSpacer, Priority.ALWAYS);

        left.getChildren().addAll(topSpacer, cards, midSpacer);
        return left;
    }

    // Construye el panel derecho con el logo decorativo.
    private VBox buildRightLogo(){
        // Carga una versión específica del logo (V2).
        ImageView logo = UiUtil.tryLoadLogo(Assets.LOGO_V2, 550);
        if (logo != null) logo.setEffect(null);

        VBox right = new VBox();
        right.setAlignment(Pos.CENTER_RIGHT);
        right.setPadding(new Insets(10, 18, 10, 10));
        if (logo != null) right.getChildren().add(logo);

        return right;
    }

    // --- Tarjeta de Login USUARIO ---
    private VBox buildUserCard(AppContext ctx, Navigator nav){
        TextField tfAlias = new TextField();
        tfAlias.setPromptText("Alias");
        setFieldSize(tfAlias);

        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Contraseña");
        setFieldSize(pfPass);

        Button enter = UiUtil.primary("Entrar");
        enter.setDefaultButton(true); // Permite activar con tecla ENTER.
        enter.setMinHeight(52);
        enter.setMaxWidth(Double.MAX_VALUE);

        // Lógica de autenticación de Usuario.
        enter.setOnAction(e -> {
            try{
                String alias = tfAlias.getText();
                String pass = pfPass.getText();

                // Valida contra la base de datos (lanza excepción si falla).
                ctx.modoUsuario.login(alias, pass);

                // Si tiene éxito, navega al Dashboard del usuario creando una sesión.
                nav.showUserShell(new UserSession(alias, pass));
            }catch(Exception ex){
                UiUtil.error("Inicio de sesión", ex.getMessage());
            }
        });

        Label title = UiUtil.h1("Usuario");
        title.setAlignment(Pos.CENTER);
        title.setMaxWidth(Double.MAX_VALUE);

        // Construcción visual de la tarjeta.
        VBox card = UiUtil.card(
                title,
                labeled("Alias", tfAlias),
                labeled("Contraseña", pfPass),
                enter
        );
        card.setMaxWidth(540);
        return card;
    }

    // --- Tarjeta de Login ADMIN ---
    private VBox buildAdminCard(Navigator nav){
        PasswordField pf = new PasswordField();
        pf.setPromptText("Contraseña");
        setFieldSize(pf);

        Button enter = UiUtil.primary("Entrar");
        enter.setDefaultButton(true);
        enter.setMinHeight(52);
        enter.setMaxWidth(Double.MAX_VALUE);

        // Lógica de autenticación de Admin (Local/Hardcoded).
        enter.setOnAction(e -> {
            String pass = pf.getText();
            if(pass != null && pass.equals(ADMIN_PASSWORD)){
                nav.showAdminShell(); // Navega al panel de administración.
            }else{
                UiUtil.error("Admin", "Contraseña incorrecta.");
            }
        });

        Label title = UiUtil.h1("Administrador");
        title.setAlignment(Pos.CENTER);
        title.setMaxWidth(Double.MAX_VALUE);

        // El alias de admin es fijo ("admin"), solo se pide pass.
        VBox aliasBox = new VBox(6, UiUtil.h2("Alias"), new Label("admin"));

        VBox card = UiUtil.card(
                title,
                aliasBox,
                labeled("Contraseña", pf),
                enter
        );
        card.setMaxWidth(540);
        return card;
    }

    // Helper para crear pares Label + Input.
    private VBox labeled(String label, Control c){
        VBox box = new VBox(6, UiUtil.h2(label), c);
        box.setFillWidth(true);
        return box;
    }

    // Helper para estandarizar el tamaño de los inputs.
    private static void setFieldSize(Control c) {
        if (c instanceof TextInputControl tic) tic.setPrefHeight(44);
        c.setMaxWidth(Double.MAX_VALUE);
    }
}