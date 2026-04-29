import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.event.ActionEvent;


import java.io.File;

// Vista del Dashboard de Administrador encargada de la gestión de Usuarios.
// Permite: Listar, Buscar, Crear manualmente e Importar masivamente (CSV/Excel).
public class AdminUsersPane extends BorderPane {

    public AdminUsersPane(AppContext ctx){
        // Configuración de estilo base (Mismo tema visual crema/vino que el resto de la app).
        getStyleClass().add("history-pane");
        setPadding(new Insets(16));
        setStyle("-fx-background-color: #FFF1C8;");

        // Título de la sección.
        Label title = UiUtil.h1("Usuarios");
        title.setStyle("-fx-text-fill: #4A0E0C; -fx-font-weight: 900;");

        // Campo de búsqueda (Filtro).
        TextField tfBuscar = new TextField();
        tfBuscar.setPromptText("Buscar (texto)");
        tfBuscar.setPrefWidth(260);

        // Botón para abrir el diálogo de creación manual.
        Button btnCrear = UiUtil.primary("Crear");

        // Botón para carga masiva.
        Button btnCsv = new Button("Cargar Excel");
        btnCsv.setStyle(
                "-fx-background-color: #4a1212;" +
                        "-fx-text-fill: #ffc543;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: 800;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-radius: 14;"
        );
        btnCsv.setEffect(null);
        btnCsv.setMinHeight(40);
        btnCsv.setMinWidth(170);

        // Ícono de lupa para la barra de búsqueda.
        ImageView iconSearch = new ImageView(
                new Image(getClass().getResourceAsStream(Assets.ICON_SEARCH))
        );
        iconSearch.setFitWidth(18);
        iconSearch.setFitHeight(18);
        iconSearch.setPreserveRatio(true);
        iconSearch.setSmooth(true);

        // Barra de herramientas superior (Toolbar).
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

        // --- Configuración de la Tabla de Usuarios ---
        TableView<Usuario> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); // Columnas ocupan todo el ancho.

        // Definición de columnas y mapeo de propiedades del objeto Usuario.
        TableColumn<Usuario,String> cNom = new TableColumn<>("Nombre");
        cNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));

        TableColumn<Usuario,String> cApe = new TableColumn<>("Apellido");
        cApe.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getApellido()));

        TableColumn<Usuario,String> cCed = new TableColumn<>("Cédula");
        cCed.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCedula()));

        TableColumn<Usuario,String> cTel = new TableColumn<>("Teléfono");
        cTel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));


        TableColumn<Usuario,String> cEmail = new TableColumn<>("Correo");
        cEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));

        TableColumn<Usuario,String> cAlias = new TableColumn<>("Alias");
        cAlias.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAlias()));

        table.getColumns().addAll(cNom, cApe, cCed, cTel, cEmail, cAlias);


        // Estilos CSS inline específicos para la tabla (Tema visual Cista).
        table.setStyle(
                "-fx-background-color: #FFF1C8;" +
                        "-fx-control-inner-background: #FFF1C8;" +
                        "-fx-control-inner-background-alt: #FFF1C8;" +
                        "-fx-table-cell-border-color: rgba(184,116,26,0.30);" +
                        "-fx-selection-bar: rgba(255,197,67,0.35);" +
                        "-fx-selection-bar-non-focused: rgba(255,197,67,0.22);"
        );

        // Listener para aplicar estilos a los encabezados de columna (Header) una vez renderizada la tabla.
        table.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin == null) return;
            // Personalización profunda de componentes internos de JavaFX mediante selectores CSS.
            table.lookupAll(".column-header-background").forEach(n ->
                    n.setStyle("-fx-background-color: #F3D9A6;")
            );
            table.lookupAll(".column-header, .filler").forEach(n ->
                    n.setStyle(
                            "-fx-background-color: #F3D9A6;" +
                                    "-fx-border-color: rgba(184,116,26,0.55);" +
                                    "-fx-border-width: 0 0 1 0;"
                    )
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

        // Lógica de filtrado en tiempo real.
        Runnable refresh = () -> {
            String q = tfBuscar.getText() == null ? "" : tfBuscar.getText().trim().toLowerCase();
            // Obtiene todos los usuarios, filtra por coincidencia parcial y actualiza la tabla.
            table.getItems().setAll(
                    ctx.userRepo.listarTodos().stream()
                            .filter(u -> q.isEmpty()
                                    || u.getNombre().toLowerCase().contains(q)
                                    || u.getApellido().toLowerCase().contains(q)
                                    || u.getCedula().toLowerCase().contains(q)
                                    || u.getTelefono().toLowerCase().contains(q)
                                    || u.getEmail().toLowerCase().contains(q)
                                    || u.getAlias().toLowerCase().contains(q))

                            .toList()
            );
        };

        // Carga inicial y binding del evento de escritura en la barra de búsqueda.
        refresh.run();
        tfBuscar.textProperty().addListener((obs,o,n)-> refresh.run());

        // --- Acción: Crear Usuario (Manual) ---
        btnCrear.setOnAction(e -> {
            Dialog<Void> d = new Dialog<>();
            d.setTitle("Crear usuario");
            d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            // Formulario dentro del diálogo.
            TextField n = new TextField(); n.setPromptText("Nombre");
            TextField a = new TextField(); a.setPromptText("Apellido");
            TextField ce = new TextField(); ce.setPromptText("Cédula");
            TextField al = new TextField(); al.setPromptText("Alias");
            TextField em = new TextField(); em.setPromptText("Correo");
            PasswordField pw = new PasswordField(); pw.setPromptText("Contraseña");
            DatePicker fn = new DatePicker(); fn.setPromptText("Fecha de nacimiento");
            TextField tel = new TextField(); tel.setPromptText("Teléfono");

            VBox box = new VBox(10,
                    UiUtil.h2("Nombre"), n,
                    UiUtil.h2("Apellido"), a,
                    UiUtil.h2("Cédula"), ce,
                    UiUtil.h2("Alias"), al,
                    UiUtil.h2("Correo"), em,
                    UiUtil.h2("Contraseña"), pw,
                    UiUtil.h2("Fecha de nacimiento"), fn,
                    UiUtil.h2("Teléfono"), tel
            );
            box.setPadding(new Insets(10));
            box.setStyle("-fx-background-color: #FFF1C8;");

            d.getDialogPane().setContent(box);

            Button okButton = (Button) d.getDialogPane()
                    .lookupButton(ButtonType.OK);

            okButton.addEventFilter(ActionEvent.ACTION, ev -> {
                try {
                    String cedula = ce.getText();
                    String telefono = tel.getText();

                    // Validaciones explícitas
                    Validador.validarCedula(cedula);
                    Validador.validarTelefono(telefono);

                    // Lógica de negocio
                    ctx.modoAdmin.crearUsuario(
                            n.getText(),
                            a.getText(),
                            cedula,
                            al.getText(),
                            em.getText(),
                            pw.getText(),
                            fn.getValue(),
                            telefono
                    );

                    UiUtil.info("Usuarios", "Usuario creado.");
                    refresh.run(); // refresca tabla

                    // 👉 si TODO sale bien, el diálogo se cerrará solo

                } catch (Exception ex) {
                    ev.consume(); // 🔴 IMPIDE que el diálogo se cierre
                    UiUtil.error("Usuarios", ex.getMessage());
                }
            });


            d.showAndWait();
        });

        // --- Acción: Importar Usuarios (Excel) ---
        btnCsv.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Seleccionar archivo de usuarios (Excel)");
            fc.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Excel", "*.xlsx")
            );

            // Abre el explorador de archivos del SO.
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

        // Layout final.
        VBox top = new VBox(10, title, bar);
        top.setAlignment(Pos.TOP_LEFT);
        top.setStyle("-fx-background-color: #FFF1C8;");

        BorderPane centerWrap = new BorderPane(table);
        centerWrap.setPadding(new Insets(10, 0, 0, 0));
        // Bordes redondeados para el contenedor de la tabla.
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