import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class WithdrawPane extends VBox {

    /** Vista de retiro: captura el monto, solicita confirmación y delega la operación al contexto de aplicación (sin lógica de negocio en la UI). */
    public WithdrawPane(AppContext ctx, UserSession session){
        setPadding(new Insets(16));
        setSpacing(14);

        Label title = UiUtil.h1("Retiro");

        TextField tfMonto = new TextField();
        tfMonto.setPromptText("Monto");

        Button retirar = UiUtil.primary("Retirar");

        // Acción secundaria: cancelar interacción sin modificar estado del sistema
        Button cancelar = new Button("Cancelar");
        cancelar.setOnAction(e ->
                ((javafx.scene.Node)e.getSource()).getScene().getRoot().requestFocus()
        );

        // Ajuste de estilo para consistencia visual con el resto de pantallas
        retirar.setStyle(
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

        retirar.setMinHeight(38);
        retirar.setMinWidth(135);

        cancelar.setMinHeight(38);
        cancelar.setMinWidth(135);

        // Evento principal: validación básica, confirmación y delegación del caso de uso
        retirar.setOnAction(e -> {
            try{
                double monto = Double.parseDouble(tfMonto.getText());

                boolean ok = UiUtil.confirm(
                        "Confirmar",
                        "Retirar $" + String.format("%.2f", monto) + "?"
                );
                if(!ok) return;

                ctx.modoUsuario.retirar(
                        session.getAlias(),
                        session.getContrasena(),
                        monto
                );

                UiUtil.info("Retiro", "Retiro realizado.");
                tfMonto.clear();

            }catch(NumberFormatException nfe){
                UiUtil.error("Retiro", "Monto inválido.");
            }catch(Exception ex){
                UiUtil.error("Retiro", ex.getMessage());
            }
        });

        HBox actions = new HBox(10, retirar, cancelar);

        // Formulario en tarjeta para mantener consistencia de estructura y estilo
        VBox form = UiUtil.card(
                UiUtil.h2("Monto"), tfMonto,
                actions
        );

        getChildren().addAll(title, form);
    }
}
