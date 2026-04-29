import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class TransferPane extends VBox {

    /** Vista de transferencia: recopila alias destino y monto, confirma la acción y delega el caso de uso al contexto de aplicación. */
    public TransferPane(AppContext ctx, UserSession session){
        setPadding(new Insets(16));
        setSpacing(14);

        Label title = UiUtil.h1("Transferir");

        TextField tfDestino = new TextField();
        tfDestino.setPromptText("Alias destino");

        TextField tfMonto = new TextField();
        tfMonto.setPromptText("Monto");

        Button confirmar = UiUtil.primary("Confirmar transferencia");

        // Acción secundaria: cancela interacción y limpia el foco sin modificar el estado del sistema
        Button cancelar = new Button("Cancelar");
        cancelar.setOnAction(e -> ((javafx.scene.Node)e.getSource()).getScene().getRoot().requestFocus());

        // Ajuste de estilo para consistencia visual con otras pantallas (no afecta lógica)
        confirmar.setStyle(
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

        confirmar.setMinHeight(38);
        confirmar.setMinWidth(135);

        cancelar.setMinHeight(38);
        cancelar.setMinWidth(135);

        // Evento principal: parseo básico, confirmación explícita y ejecución vía capa de aplicación
        confirmar.setOnAction(e -> {
            try{
                String dest = tfDestino.getText();
                double monto = Double.parseDouble(tfMonto.getText());

                boolean ok = UiUtil.confirm(
                        "Confirmar",
                        "Transferir $" + String.format("%.2f", monto) + " a @" + dest + "?"
                );
                if(!ok) return;

                ctx.modoUsuario.transferir(session.getAlias(), session.getContrasena(), dest, monto);
                UiUtil.info("Transferencia", "Transferencia realizada.");
                tfDestino.clear();
                tfMonto.clear();

            }catch(NumberFormatException nfe){
                UiUtil.error("Transferencia", "Monto inválido.");
            }catch(Exception ex){
                UiUtil.error("Transferencia", ex.getMessage());
            }
        });

        HBox actions = new HBox(10, confirmar, cancelar);

        // Formulario agrupado para consistencia visual y reutilización de estilos (UiUtil.card)
        VBox form = UiUtil.card(
                UiUtil.h2("Alias destino"), tfDestino,
                UiUtil.h2("Monto"), tfMonto,
                actions
        );

        getChildren().addAll(title, form);
    }
}
