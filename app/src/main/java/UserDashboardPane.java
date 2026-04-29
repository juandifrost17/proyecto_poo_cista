import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class UserDashboardPane extends VBox {

    /** Vista principal del modo usuario: presenta saldo, accesos directos y un resumen de movimientos recientes, delegando consultas y navegación a otras capas. */
    public UserDashboardPane(AppContext ctx, UserSession session, UserShellView shell){
        setSpacing(14);
        setPadding(new Insets(16));

        // Encabezado de la sección (estilo en paleta)
        Label title = UiUtil.h1("Dashboard");
        title.setStyle("-fx-text-fill: #FFD97A;");

        // Consulta de saldo a través de la capa de aplicación (la UI no calcula ni modifica el estado financiero)
        double saldo = ctx.modoUsuario.saldo(session.getAlias(), session.getContrasena());

        Label balanceTitle = UiUtil.h2("Saldo actual");
        balanceTitle.setStyle("-fx-text-fill: #4A0E0C;");

        Label balance = new Label(String.format("$ %.2f", saldo));
        balance.getStyleClass().add("balance");
        balance.setStyle(
                "-fx-text-fill: #4A0E0C;" +
                        "-fx-font-size: 26px;" +
                        "-fx-font-weight: 800;"
        );

        VBox saldoCard = UiUtil.card(balanceTitle, balance);

        // Acciones rápidas: botones que únicamente enrutan a pantallas específicas mediante el shell
        Button bTransfer = UiUtil.primary("Transferir");
        Button bDeposit  = UiUtil.primary("Depósito");
        Button bWithdraw = UiUtil.primary("Retiro");
        Button bPay      = UiUtil.primary("Pagar Servicio");

        Button bHist = UiUtil.secondary("Historial");
        bHist.setStyle(
                "-fx-background-color: #4a1212;" +
                        "-fx-text-fill: #ffc543;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-radius: 14;"
        );
        bHist.setEffect(null);
        bHist.setMinHeight(44);

        bTransfer.setOnAction(e -> shell.goTo("transfer"));
        bDeposit.setOnAction(e -> shell.goTo("deposit"));
        bWithdraw.setOnAction(e -> shell.goTo("withdraw"));
        bPay.setOnAction(e -> shell.goTo("pay"));
        bHist.setOnAction(e -> shell.goTo("history"));

        HBox row1 = new HBox(10, bTransfer, bDeposit, bWithdraw, bPay);
        row1.setAlignment(Pos.CENTER_LEFT);
        row1.setFillHeight(true);

        VBox actions = UiUtil.card(UiUtil.h2("Acciones"), row1, bHist);

        // Resumen de movimientos recientes (limitado para presentación; no reemplaza el historial completo)
        VBox last = new VBox(6);
        Label lastTitle = UiUtil.h2("Últimos movimientos");
        lastTitle.setStyle("-fx-text-fill: #4A0E0C;");
        last.getChildren().add(lastTitle);

        for(Transaccion t : ctx.modoUsuario.historial(session.getAlias(), session.getContrasena()).stream().limit(5).toList()){
            Label l = UiUtil.muted(t.toString());
            l.setStyle("-fx-text-fill: #4A0E0C;");
            last.getChildren().add(l);
        }
        VBox lastCard = UiUtil.card(last);

        getChildren().addAll(title, saldoCard, actions, lastCard);
    }
}
