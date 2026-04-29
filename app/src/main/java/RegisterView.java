import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class RegisterView extends BorderPane {

    /** Vista de registro: construye el formulario de creación de cuenta y delega el alta del usuario a la capa de aplicación (sin lógica de negocio en la UI). */
    public RegisterView(AppContext ctx, Navigator nav) {
        setPadding(new Insets(24));

        // Sección izquierda: identidad visual (logo) sin impacto en el estado del sistema
        ImageView logo = UiUtil.tryLoadLogo(Assets.LOGO_V2, 550);
        if (logo != null) logo.setEffect(null);

        VBox left = new VBox();
        left.setAlignment(Pos.CENTER_LEFT);
        left.setPadding(new Insets(10, 18, 10, 10));
        if (logo != null) left.getChildren().add(logo);

        // Sección derecha: captura de datos; la validación se realiza en la capa de aplicación/dominio
        TextField tfNombre = new TextField();
        TextField tfApellido = new TextField();
        TextField tfCorreo = new TextField();
        TextField tfCedula = new TextField();
        TextField tfAlias = new TextField();
        PasswordField pfPass = new PasswordField();
        DatePicker dpNacimiento = new DatePicker();
        TextField tfTelefono = new TextField();

        tfNombre.setPromptText("Nombre");
        tfApellido.setPromptText("Apellido");
        tfCorreo.setPromptText("Correo");
        tfCedula.setPromptText("Cédula");
        tfAlias.setPromptText("Alias");
        pfPass.setPromptText("Contraseña");
        dpNacimiento.setPromptText("Fecha de nacimiento");
        tfTelefono.setPromptText("Teléfono (593XXXXXXXXX o +593XXXXXXXXX)");

        // Normaliza tamaño de controles para consistencia visual y usabilidad
        setFieldSize(tfNombre);
        setFieldSize(tfApellido);
        setFieldSize(tfCorreo);
        setFieldSize(tfCedula);
        setFieldSize(tfAlias);
        setFieldSize(pfPass);
        setFieldSize(dpNacimiento);
        setFieldSize(tfTelefono);

        Button create = UiUtil.primary("Crear cuenta");
        Button cancel = UiUtil.secondary("Cancelar");

        create.setMinHeight(52);
        cancel.setMinHeight(44);

        // Acción secundaria: navegación sin modificar el estado del modelo
        cancel.setStyle(
                "-fx-background-color: #4a1212;" +
                        "-fx-text-fill: #ffc543;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: 700;"
        );
        cancel.setEffect(null);
        cancel.setOnAction(e -> nav.showLanding());

        // Acción principal: delega el registro al caso de uso, y la UI se limita a feedback y navegación
        create.setOnAction(e -> {
            try {
                ctx.modoUsuario.registrar(
                        tfNombre.getText(),
                        tfApellido.getText(),
                        tfCedula.getText(),
                        tfAlias.getText(),
                        tfCorreo.getText(),
                        pfPass.getText(),
                        dpNacimiento.getValue(),
                        tfTelefono.getText()
                );
                UiUtil.info("Registro", "Cuenta creada. Inicia sesión con tu alias.");
                nav.showLogin();
            } catch (Exception ex) {
                UiUtil.error("Registro", ex.getMessage());
            }
        });

        // Encabezado del formulario (presentación)
        Label title = UiUtil.h1("Registro");
        title.setAlignment(Pos.CENTER);
        title.setMaxWidth(Double.MAX_VALUE);

        // Composición del formulario en tarjeta para reutilizar estilos y mantener estructura homogénea
        VBox formCard = UiUtil.card(
                title,
                labeled("Nombre", tfNombre),
                labeled("Apellido", tfApellido),
                labeled("Correo", tfCorreo),
                labeled("Cédula", tfCedula),
                labeled("Alias", tfAlias),
                labeled("Contraseña", pfPass),
                labeled("Fecha de nacimiento", dpNacimiento),
                labeled("Teléfono", tfTelefono),
                actions(create, cancel)
        );
        formCard.setMaxWidth(540);

        // Alineación vertical del formulario para mantener balance visual con el logo
        VBox right = new VBox(22);
        right.setAlignment(Pos.CENTER_LEFT);
        right.setPadding(new Insets(24, 10, 24, 24));
        right.setMaxWidth(600);

        Region topSpacer = new Region();
        Region midSpacer = new Region();
        VBox.setVgrow(topSpacer, Priority.ALWAYS);
        VBox.setVgrow(midSpacer, Priority.ALWAYS);

        right.getChildren().addAll(topSpacer, formCard, midSpacer);

        // Layout principal en dos columnas: branding (izquierda) y formulario (derecha)
        HBox root = new HBox(32, left, right);
        root.setAlignment(Pos.CENTER);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);

        setCenter(root);
    }

    /** Ajusta altura preferida y ancho máximo para estandarizar controles de entrada. */
    private static void setFieldSize(Control c) {
        if (c instanceof TextInputControl tic) tic.setPrefHeight(44);
        if (c instanceof DatePicker dp) dp.setPrefHeight(44);
        c.setMaxWidth(Double.MAX_VALUE);
    }

    /** Agrupa etiqueta + control para mantener consistencia y legibilidad del formulario. */
    private VBox labeled(String label, Control c) {
        VBox box = new VBox(6, UiUtil.h2(label), c);
        box.setFillWidth(true);
        return box;
    }

    /** Contenedor de acciones que prioriza el botón principal y conserva alineación uniforme. */
    private HBox actions(Button primary, Button secondary) {
        primary.setMaxWidth(Double.MAX_VALUE);
        HBox h = new HBox(12, primary, secondary);
        h.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(primary, Priority.ALWAYS);
        return h;
    }
}
