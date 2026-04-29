import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;

// Panel de Administración para la gestión del catálogo de Servicios.
public class AdminServicesPane extends BorderPane {

    public AdminServicesPane(AppContext ctx){
        // Configuración visual base: Fondo Crema (#FFF1C8) y padding.
        getStyleClass().add("history-pane");
        setPadding(new Insets(16));
        setStyle("-fx-background-color: #FFF1C8;");

        // Título de sección con tipografía de alto contraste (Color Vino).
        Label title = UiUtil.h1("Servicios");
        title.setStyle("-fx-text-fill: #4A0E0C; -fx-font-weight: 900;");

        // --- Barra de Herramientas ---

        // Campo de búsqueda.
        TextField tfBuscar = new TextField();
        tfBuscar.setPromptText("Buscar (texto)");
        tfBuscar.setPrefWidth(260);

        // Botón de creación manual (Estilo primario estándar).
        Button btnCrear = UiUtil.primary("Crear");

        // Botón de carga masiva (Estilo personalizado: Vino con texto dorado).
        Button btnCsv = new Button("Cargar Excel");
        btnCsv.setStyle(
                "-fx-background-color: #4a1212;" +
                        "-fx-text-fill: #ffc543;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: 800;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-radius: 14;"
        );
        btnCsv.setEffect(null); // Quita efectos de sombra por defecto para un look "plano".
        btnCsv.setMinHeight(40);
        btnCsv.setMinWidth(170);

        // Elemento decorativo: Ícono de lupa.
        ImageView iconSearch = new ImageView(
                new Image(getClass().getResourceAsStream(Assets.ICON_SEARCH))
        );
        iconSearch.setFitWidth(18);
        iconSearch.setFitHeight(18);
        iconSearch.setPreserveRatio(true);
        iconSearch.setSmooth(true);

        // Contenedor de herramientas (Toolbar) con borde inferior sutil.
        ToolBar bar = new ToolBar(
                btnCrear,
                btnCsv,
                new Separator(),
                iconSearch,
                tfBuscar
        );
        bar.setStyle(
                "-fx-background-color: #FFF1C8;" +
                        "-fx-border-color: rgba(184,116,26,0.45);" +
                        "-fx-border-width: 0 0 1 0;"
        );

        // --- Configuración de la Tabla ---
        TableView<Servicio> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Mapeo de columnas a propiedades del objeto Servicio.
        TableColumn<Servicio,String> cCod = new TableColumn<>("Código");
        cCod.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));

        TableColumn<Servicio,String> cNom = new TableColumn<>("Nombre");
        cNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));

        TableColumn<Servicio,String> cPre = new TableColumn<>("Valor");
        cPre.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getValor())));

        table.getColumns().addAll(cCod, cNom, cPre);

        // Personalización CSS profunda para eliminar los colores azules por defecto de JavaFX
        // y reemplazarlos por la paleta Crema/Vino/Dorado.
        table.setStyle(
                "-fx-background-color: #FFF1C8;" +
                        "-fx-control-inner-background: #FFF1C8;" +
                        "-fx-control-inner-background-alt: #FFF1C8;" +
                        "-fx-table-cell-border-color: rgba(184,116,26,0.30);" +
                        "-fx-selection-bar: rgba(255,197,67,0.35);" +
                        "-fx-selection-bar-non-focused: rgba(255,197,67,0.22);"
        );

        // Listener para estilizar los encabezados (Headers) una vez se renderizan.
        table.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin == null) return;
            table.lookupAll(".column-header-background").forEach(n ->
                    n.setStyle("-fx-background-color: #F3D9A6;")
            );
            table.lookupAll(".column-header, .filler").forEach(n ->
                    n.setStyle("-fx-background-color: #F3D9A6; -fx-border-color: rgba(184,116,26,0.55); -fx-border-width: 0 0 1 0;")
            );
            table.lookupAll(".column-header .label").forEach(n ->
                    n.setStyle("-fx-text-fill: #4A0F0D; -fx-font-weight: 900;")
            );
            table.lookupAll(".table-cell").forEach(n ->
                    n.setStyle("-fx-text-fill: #4A0F0D;")
            );
            table.lookupAll(".placeholder .label").forEach(n ->
                    n.setStyle("-fx-text-fill: #4A0F0D; -fx-font-weight: 700;")
            );
        });

        // --- Lógica de Negocio: Filtrado ---
        Runnable refresh = () -> {
            String q = tfBuscar.getText() == null ? "" : tfBuscar.getText().trim().toLowerCase();
            // Filtra la lista en memoria buscando coincidencias en Código o Nombre.
            table.getItems().setAll(
                    ctx.serviceRepo.listarTodos().stream()
                            .filter(s -> q.isEmpty()
                                    || s.getCodigo().toLowerCase().contains(q)
                                    || s.getNombre().toLowerCase().contains(q))
                            .toList()
            );
        };

        // Hooks para refresco automático.
        refresh.run();
        tfBuscar.textProperty().addListener((obs,o,n)-> refresh.run());

        // --- Acción: Crear Servicio (Diálogo Modal) ---
        btnCrear.setOnAction(e -> {
            Dialog<Void> d = new Dialog<>();
            d.setTitle("Crear servicio");
            d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            TextField cod = new TextField(); cod.setPromptText("Código (ej: LUZ01)");
            TextField nom = new TextField(); nom.setPromptText("Nombre");
            TextField pre = new TextField(); pre.setPromptText("Precio");

            VBox box = new VBox(10,
                    UiUtil.h2("Código"), cod,
                    UiUtil.h2("Nombre"), nom,
                    UiUtil.h2("Precio"), pre
            );
            box.setPadding(new Insets(10));
            box.setStyle("-fx-background-color: #FFF1C8;"); // Fondo consistente en el diálogo.

            d.getDialogPane().setContent(box);

            d.setResultConverter(bt -> {
                if(bt == ButtonType.OK){
                    try{
                        double precio = Double.parseDouble(pre.getText());
                        // Llamada a la fachada administrativa.
                        ctx.modoAdmin.crearServicio(cod.getText(), nom.getText(), precio);
                        UiUtil.info("Servicios", "Servicio creado.");
                        refresh.run();
                    }catch(NumberFormatException nfe){
                        UiUtil.error("Servicios", "Precio inválido.");
                    }catch(Exception ex){
                        UiUtil.error("Servicios", ex.getMessage());
                    }
                }
                return null;
            });

            d.showAndWait();
        });

        // --- Acción: Importar Servicios (Excel) ---
        btnCsv.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Seleccionar archivo de servicios (Excel)");
            fc.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Excel", "*.xlsx")
            );
            File file = fc.showOpenDialog(getScene() != null ? getScene().getWindow() : null);
            if(file == null) return;

            try{
                String name = file.getName().toLowerCase();

                if(!name.endsWith(".xlsx")){
                    UiUtil.error("Importación Usuarios", "Solo se permiten archivos Excel (.xlsx).");
                    return;
                }

                ResultadoImportacion res =
                        ctx.modoAdmin.cargarDesdeExcel(file.getAbsolutePath());

                UiUtil.info("Importación Usuarios",
                        "Cargados: " + res.getUsuariosCargados() +
                                " | Fallidos: " + res.getUsuariosFallidos());
                refresh.run();

            }catch(Exception ex){
                UiUtil.error("Importación Usuarios", ex.getMessage());
            }

        });

        // Layout final
        VBox top = new VBox(10, title, bar);
        top.setAlignment(Pos.TOP_LEFT);
        top.setStyle("-fx-background-color: #FFF1C8;");

        BorderPane centerWrap = new BorderPane(table);
        centerWrap.setPadding(new Insets(10, 0, 0, 0));
        // Bordes redondeados y color de borde.
        centerWrap.setStyle(
                "-fx-background-color: #FFF1C8;" +
                        "-fx-border-color: rgba(184,116,26,0.45);" +
                        "-fx-border-width: 1;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;"
        );

        setTop(top);
        setCenter(centerWrap);
    }
}