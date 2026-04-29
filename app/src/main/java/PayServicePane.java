import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class PayServicePane extends VBox {

    /** Vista de pago de servicios: permite seleccionar un servicio, capturar el monto y delegar el pago al caso de uso correspondiente. */
    public PayServicePane(AppContext ctx, UserSession session){
        setPadding(new Insets(16));
        setSpacing(14);

        Label title = UiUtil.h1("Pagar Servicio");

        // Selector de servicios cargado desde la capa de aplicación (la UI no mantiene catálogo propio)
        ComboBox<Servicio> cbServicios = new ComboBox<>();
        cbServicios.getItems().setAll(ctx.modoUsuario.listarServicios());
        if(!cbServicios.getItems().isEmpty()) cbServicios.getSelectionModel().selectFirst();

        TextField tfMonto = new TextField();
        tfMonto.setPromptText("Confirme su pago ingresando el monto exacto del servicio");

        Button pagar = UiUtil.primary("Pagar");

        // Acción secundaria: cancela interacción sin modificar el estado del dominio
        Button cancelar = new Button("Cancelar");
        cancelar.setOnAction(e -> ((javafx.scene.Node)e.getSource()).getScene().getRoot().requestFocus());

        // Ajustes de estilo para consistencia visual con otras pantallas (no afecta lógica)
        pagar.setStyle(
                "-fx-font-size: 15px;" +
                        "-fx-font-weight: 700;"
        );

        cancelar.setStyle(
                "-fx-background-color: #4a1212;" +
                        "-fx-text-fill: #ffc543;" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-radius: 14;"
        );
        cancelar.setEffect(null);

        pagar.setMinHeight(38);
        pagar.setMinWidth(135);

        cancelar.setMinHeight(38);
        cancelar.setMinWidth(135);

        // Flujo principal: validación mínima en UI, confirmación y ejecución delegada a la capa de aplicación
        pagar.setOnAction(e -> {
            try{
                Servicio s = cbServicios.getValue();
                if(s == null){
                    UiUtil.error("Pago", "Selecciona un servicio.");
                    return;
                }

                double monto = Double.parseDouble(tfMonto.getText());

                boolean ok = UiUtil.confirm(
                        "Confirmar",
                        "Pagar " + s.getCodigo() + " - " + s.getNombre()
                                + " por $" + String.format("%.2f", monto) + "?"
                );
                if(!ok) return;

                // Regla de consistencia UI-backend: el backend paga por código usando el valor del servicio;
                // por ello se controla que el monto ingresado coincida con el valor configurado.
                if(Math.abs(monto - s.getValor()) > 0.0001){
                    UiUtil.error(
                            "Pago",
                            "El monto debe ser igual al valor del servicio: $"
                                    + String.format("%.2f", s.getValor())
                    );
                    return;
                }

                ctx.modoUsuario.pagarServicio(
                        session.getAlias(),
                        session.getContrasena(),
                        s.getCodigo()
                );

                UiUtil.info("Pago", "Pago realizado.");
                tfMonto.clear();

            }catch(NumberFormatException nfe){
                UiUtil.error("Pago", "Monto inválido.");
            }catch(Exception ex){
                UiUtil.error("Pago", ex.getMessage());
            }
        });

        HBox actions = new HBox(10, pagar, cancelar);

        // Formulario encapsulado en tarjeta para mantener estructura homogénea en la interfaz
        VBox form = UiUtil.card(
                UiUtil.h2("Servicio"), cbServicios,
                UiUtil.h2("Ingrese el monto exacto del servicio"), tfMonto,
                actions
        );

        getChildren().addAll(title, form);
    }
}
