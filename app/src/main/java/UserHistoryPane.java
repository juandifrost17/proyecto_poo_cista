import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class UserHistoryPane extends BorderPane {

    /** Vista de historial del usuario, encargada de presentar transacciones y aplicar filtros de visualización sin lógica de negocio. */
    public UserHistoryPane(AppContext ctx, UserSession session){
        getStyleClass().add("history-pane");
        setPadding(new Insets(16));

        // Estilo base de la vista (paleta clara para lectura)
        setStyle("-fx-background-color: #FFF1C8;");

        // Título de la sección
        Label title = UiUtil.h1("Historial");
        title.setStyle("-fx-text-fill: #4A0E0C; -fx-font-weight: 900;");

        // Filtros de visualización (tipo y búsqueda textual)
        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll("Todos", "Deposito", "Retiro", "Transferencia", "PagoServicio");
        cbTipo.getSelectionModel().selectFirst();

        TextField tfBuscar = new TextField();
        tfBuscar.setPromptText("Buscar (texto)");
        tfBuscar.setPrefWidth(260);

        Label lblTipo = new Label("Tipo:");
        lblTipo.setStyle("-fx-text-fill: #4A0E0C; -fx-font-weight: 700;");

        // Icono de búsqueda (recurso visual, sin lógica)
        ImageView iconSearch = new ImageView(
                new Image(getClass().getResourceAsStream(Assets.ICON_SEARCH))
        );
        iconSearch.setFitWidth(18);
        iconSearch.setFitHeight(18);
        iconSearch.setPreserveRatio(true);
        iconSearch.setSmooth(true);

        ToolBar filters = new ToolBar(
                lblTipo, cbTipo,
                new Separator(),
                iconSearch, tfBuscar
        );

        filters.setStyle(
                "-fx-background-color: #FFF1C8;" +
                        "-fx-border-color: rgba(184,116,26,0.45);" +
                        "-fx-border-width: 0 0 1 0;"
        );

        // Tabla de transacciones (solo presentación)
        TableView<Transaccion> table = new TableView<>();

        TableColumn<Transaccion,String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getClass().getSimpleName())
        );

        TableColumn<Transaccion,String> colMonto = new TableColumn<>("Monto");
        colMonto.setCellValueFactory(c ->
                new SimpleStringProperty(String.format("%.2f", c.getValue().getMonto()))
        );

        TableColumn<Transaccion,String> colDetalle = new TableColumn<>("Detalle");
        colDetalle.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().toString())
        );

        table.getColumns().addAll(colTipo, colMonto, colDetalle);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.setStyle(
                "-fx-background-color: #FFF1C8;" +
                        "-fx-control-inner-background: #FFF1C8;" +
                        "-fx-control-inner-background-alt: #FFF1C8;" +
                        "-fx-table-cell-border-color: rgba(184,116,26,0.30);" +
                        "-fx-selection-bar: rgba(255,197,67,0.35);" +
                        "-fx-selection-bar-non-focused: rgba(255,197,67,0.22);"
        );

        // Refresco centralizado: obtiene historial y aplica filtros locales de UI
        Runnable refresh = () -> {
            String tipo = cbTipo.getValue();
            String q = tfBuscar.getText() == null ? "" : tfBuscar.getText().trim().toLowerCase();
            table.getItems().setAll(
                    ctx.modoUsuario.historial(session.getAlias(), session.getContrasena()).stream()
                            .filter(t -> "Todos".equals(tipo)
                                    || t.getClass().getSimpleName().equalsIgnoreCase(tipo))
                            .filter(t -> q.isEmpty()
                                    || t.toString().toLowerCase().contains(q))
                            .toList()
            );
        };

        cbTipo.setOnAction(e -> refresh.run());
        tfBuscar.textProperty().addListener((obs, o, n) -> refresh.run());

        refresh.run();

        VBox top = new VBox(10, title, filters);
        top.setAlignment(Pos.TOP_LEFT);
        top.setStyle("-fx-background-color: #FFF1C8;");
        setTop(top);

        // Contenedor central con borde para contraste visual
        BorderPane centerWrap = new BorderPane(table);
        centerWrap.setPadding(new Insets(10, 0, 0, 0));
        centerWrap.setStyle(
                "-fx-background-color: #FFF1C8;" +
                        "-fx-border-color: rgba(184,116,26,0.45);" +
                        "-fx-border-width: 1;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;"
        );
        setCenter(centerWrap);
    }
}
