import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

// Panel de Auditoría/Historial Global del Dashboard Admin.
public class AdminHistoryPane extends BorderPane {

    public AdminHistoryPane(AppContext ctx){
        // Configuración base y padding.
        getStyleClass().add("history-pane");
        setPadding(new Insets(16));

        // Aplicación del tema visual "Cista" (Fondo Crema).
        setStyle("-fx-background-color: #FFF1C8;");

        // Encabezado con tipografía de alto contraste (Color Vino).
        Label title = UiUtil.h1("Historial global");
        title.setStyle("-fx-text-fill: #4A0E0C; -fx-font-weight: 900;");

        // --- Filtros de Búsqueda ---

        // 1. Filtro por Tipo de Transacción (Polimorfismo).
        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll("Todos", "Deposito", "Retiro", "Transferencia", "PagoServicio");
        cbTipo.getSelectionModel().selectFirst();

        // 2. Filtro por Alias de Usuario.
        TextField tfAlias = new TextField();
        tfAlias.setPromptText("Alias (opcional)");
        tfAlias.setPrefWidth(240);

        Label lblTipo = new Label("Tipo:");
        lblTipo.setStyle("-fx-text-fill: #4A0E0C; -fx-font-weight: 700;");

        // Decoración: Ícono de Lupa.
        ImageView iconSearch = new ImageView(
                new Image(getClass().getResourceAsStream(Assets.ICON_SEARCH))
        );
        iconSearch.setFitWidth(18);
        iconSearch.setFitHeight(18);
        iconSearch.setPreserveRatio(true);
        iconSearch.setSmooth(true);

        // Barra de herramientas que agrupa los filtros.
        ToolBar filters = new ToolBar(
                lblTipo, cbTipo,
                new Separator(),
                iconSearch, tfAlias
        );
        // Estilo integrado con el fondo crema y borde inferior sutil.
        filters.setStyle(
                "-fx-background-color: #FFF1C8;" +
                        "-fx-border-color: rgba(184,116,26,0.45);" +
                        "-fx-border-width: 0 0 1 0;"
        );

        // --- Tabla de Resultados ---
        TableView<Transaccion> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Columna Tipo: Usa el nombre de la clase Java (Reflection simple) para identificar qué operación es.
        TableColumn<Transaccion,String> cTipo = new TableColumn<>("Tipo");
        cTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClass().getSimpleName()));

        // Columna Monto: Formateo a 2 decimales.
        TableColumn<Transaccion,String> cMonto = new TableColumn<>("Monto");
        cMonto.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getMonto())));

        // Columna Usuario: Quién originó la transacción.
        TableColumn<Transaccion,String> cOrigen = new TableColumn<>("Usuario");
        cOrigen.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAliasUsuario()));

        // Columna Detalle: Usa el toString() de la transacción para información extra (destino, servicio, etc.).
        TableColumn<Transaccion,String> cDetalle = new TableColumn<>("Detalle");
        cDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().toString()));

        table.getColumns().addAll(cTipo, cMonto, cOrigen, cDetalle);

        // Estilos CSS inline para la tabla (Background crema, selección dorada suave).
        table.setStyle(
                "-fx-background-color: #FFF1C8;" +
                        "-fx-control-inner-background: #FFF1C8;" +
                        "-fx-control-inner-background-alt: #FFF1C8;" +
                        "-fx-table-cell-border-color: rgba(184,116,26,0.30);" +
                        "-fx-selection-bar: rgba(255,197,67,0.35);" +
                        "-fx-selection-bar-non-focused: rgba(255,197,67,0.22);"
        );

        // --- Lógica de Filtrado Reactivo ---
        Runnable refresh = () -> {
            String tipo = cbTipo.getValue();
            String alias = tfAlias.getText() == null ? "" : tfAlias.getText().trim().toLowerCase();

            // Stream Pipeline:
            // 1. Obtiene todas las transacciones.
            // 2. Filtra por tipo de clase (si no es "Todos").
            // 3. Filtra por coincidencia parcial de alias.
            // 4. Actualiza la lista observable de la tabla.
            table.getItems().setAll(
                    ctx.txRepo.listarTodas().stream()
                            .filter(t -> "Todos".equals(tipo) || t.getClass().getSimpleName().equalsIgnoreCase(tipo))
                            .filter(t -> alias.isEmpty()
                                    || (t.getAliasUsuario() != null && t.getAliasUsuario().toLowerCase().contains(alias)))
                            .toList()
            );
        };

        // Listeners: Cualquier cambio en el combo o texto dispara el refresco inmediato.
        cbTipo.setOnAction(e -> refresh.run());
        tfAlias.textProperty().addListener((obs,o,n)-> refresh.run());

        // Carga inicial.
        refresh.run();

        // Layout final.
        VBox top = new VBox(10, title, filters);
        top.setAlignment(Pos.TOP_LEFT);
        top.setStyle("-fx-background-color: #FFF1C8;");
        setTop(top);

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