import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

public class UserShellView extends BorderPane {

    // Dependencias de UI/navegación y contexto de sesión (la vista coordina pantallas, no ejecuta negocio)
    private final AppContext ctx;
    private final Navigator nav;
    private final UserSession session;

    // Contenedor central donde se intercambian dinámicamente las vistas del modo usuario
    private final StackPane content = new StackPane();

    /** Contenedor principal del modo usuario: compone top bar, menú lateral y área de contenido, y enruta a las pantallas internas. */
    public UserShellView(AppContext ctx, Navigator nav, UserSession session){
        this.ctx = ctx;
        this.nav = nav;
        this.session = session;

        setStyle("-fx-background-color: #6B1A16;");

        setTop(buildTopBar());
        setLeft(buildSideMenu());
        setCenter(content);

        showDashboard();
    }

    /** Barra superior con identidad visual, contexto del usuario autenticado y acción de cierre de sesión. */
    private Node buildTopBar(){
        Usuario u = ctx.userRepo.buscarPorAlias(session.getAlias());

        ImageView logo = UiUtil.tryLoadLogo(Assets.LOGO_V4, 120);
        if (logo != null) logo.setEffect(null);

        Label who = new Label(u.getNombre() + " " + u.getApellido() + " · @" + u.getAlias());
        who.getStyleClass().add("muted");
        who.setStyle("-fx-text-fill: #FFD97A;");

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
        logout.setEffect(null);
        logout.setMinHeight(40);

        HBox right = new HBox(12, who, logout);
        right.setAlignment(Pos.CENTER_RIGHT);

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

    /** Menú lateral del modo usuario: concentra accesos a operaciones y se limita a navegación entre vistas. */
    private Node buildSideMenu(){
        VBox menu = new VBox(6);
        menu.setPadding(new Insets(12));
        menu.setPrefWidth(210);

        menu.setStyle(
                "-fx-background-color: #4A1212;" +
                        "-fx-border-color: rgba(255, 197, 67, 0.25);" +
                        "-fx-border-width: 0 1 0 0;"
        );

        Button bDash     = navBtn("Dashboard", this::showDashboard);
        Button bTransfer = navBtn("Transferir", this::showTransfer);
        Button bDeposit  = navBtn("Depósito", this::showDeposit);
        Button bWithdraw = navBtn("Retiro", this::showWithdraw);
        Button bPay      = navBtn("Pagar Servicio", this::showPayService);
        Button bHist     = navBtn("Historial", this::showHistory);

        menu.getChildren().addAll(bDash, bTransfer, bDeposit, bWithdraw, bPay, bHist);
        return menu;
    }

    /** Crea un botón de navegación consistente y ejecuta la acción asociada al presionarlo. */
    private Button navBtn(String text, Runnable action){
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setMinHeight(40);
        b.setOnAction(e -> action.run());

        b.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #FFD97A;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 10 12 10 12;" +
                        "-fx-background-radius: 12;"
        );

        // Feedback visual (hover) para usabilidad; no altera estado de negocio
        b.setOnMouseEntered(e -> b.setStyle(
                "-fx-background-color: rgba(255, 197, 67, 0.14);" +
                        "-fx-text-fill: #FFD97A;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 10 12 10 12;" +
                        "-fx-background-radius: 12;"
        ));
        b.setOnMouseExited(e -> b.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #FFD97A;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 10 12 10 12;" +
                        "-fx-background-radius: 12;"
        ));

        return b;
    }

    /** Reemplaza el contenido central por una vista específica, manteniendo constante el “shell” de navegación. */
    private void setContent(Node node){
        content.getChildren().setAll(node);
        BorderPane.setMargin(content, new Insets(16));
        content.setStyle("-fx-background-color: transparent;");
    }

    // Carga de pantallas internas del modo usuario (cada una concentra su propia UI)
    private void showDashboard(){ setContent(new UserDashboardPane(ctx, session, this)); }
    private void showTransfer(){ setContent(new TransferPane(ctx, session)); }
    private void showDeposit(){ setContent(new DepositPane(ctx, session)); }
    private void showWithdraw(){ setContent(new WithdrawPane(ctx, session)); }
    private void showPayService(){ setContent(new PayServicePane(ctx, session)); }
    private void showHistory(){ setContent(new UserHistoryPane(ctx, session)); }

    /** Navegación programática entre secciones del modo usuario (útil para accesos directos desde el dashboard). */
    public void goTo(String target){
        switch (target){
            case "transfer" -> showTransfer();
            case "deposit" -> showDeposit();
            case "withdraw" -> showWithdraw();
            case "pay" -> showPayService();
            case "history" -> showHistory();
            default -> showDashboard();
        }
    }
}
