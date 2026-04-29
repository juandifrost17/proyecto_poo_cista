import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

// Vista de formulario para realizar Depósitos (Cargar saldo).
// Hereda de VBox para apilar los elementos verticalmente.
public class DepositPane extends VBox {

    public DepositPane(AppContext ctx, UserSession session){
        // Configuración del layout vertical base.
        setPadding(new Insets(16));
        setSpacing(14);

        Label title = UiUtil.h1("Depósito");

        // --- Campos del Formulario ---
        TextField tfMonto = new TextField();
        tfMonto.setPromptText("Monto");

        // Selección del origen de los fondos.
        // Nota: En este prototipo es solo visual, simula una pasarela de pagos.
        ComboBox<String> cbMedio = new ComboBox<>();
        cbMedio.getItems().addAll("Tarjeta Débito", "Tarjeta Crédito", "Transferencia bancaria");
        cbMedio.getSelectionModel().selectFirst();

        // --- Botones de Acción ---
        Button depositar = UiUtil.primary("Depositar");
        Button cancelar = new Button("Cancelar");

        // Acción simple para cancelar: Limpia el campo de monto.
        cancelar.setOnAction(e -> tfMonto.clear());

        // Estilos CSS inline (Tema Vino/Dorado).
        depositar.setStyle(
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
        cancelar.setEffect(null); // Elimina sombras para un look "Flat".

        // Definición de tamaño mínimo para uniformidad visual.
        depositar.setMinHeight(38);
        depositar.setMinWidth(135);

        cancelar.setMinHeight(38);
        cancelar.setMinWidth(135);

        // --- Lógica de Negocio (Evento Click) ---
        depositar.setOnAction(e -> {
            try{
                // 1. Parsing y validación básica de entrada.
                double monto = Double.parseDouble(tfMonto.getText());

                // 2. Diálogo de confirmación antes de proceder.
                boolean ok = UiUtil.confirm("Confirmar", "Depositar $" + String.format("%.2f", monto) + " (" + cbMedio.getValue() + ")?");
                if(!ok) return;

                // 3. Llamada a la capa de negocio (Fachada ModoUsuario).
                // Se pasa la sesión actual para validar identidad y ejecutar la transacción.
                ctx.modoUsuario.depositar(session.getAlias(), session.getContrasena(), monto);

                // 4. Feedback visual de éxito.
                UiUtil.info("Depósito", "Depósito realizado.");
                tfMonto.clear();
            }catch(NumberFormatException nfe){
                UiUtil.error("Depósito", "Monto inválido (debe ser numérico).");
            }catch(Exception ex){
                // Captura errores de negocio (ej. monto negativo) lanzados por el modelo.
                UiUtil.error("Depósito", ex.getMessage());
            }
        });

        // Layout visual: Agrupa los inputs en una "tarjeta" (Card) con fondo claro.
        VBox form = UiUtil.card(
                UiUtil.h2("Monto"), tfMonto,
                UiUtil.h2("Medio de pago"), cbMedio,
                new javafx.scene.layout.HBox(10, depositar, cancelar)
        );

        getChildren().addAll(title, form);
    }
}