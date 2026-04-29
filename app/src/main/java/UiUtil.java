import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

import java.io.File;
import java.io.InputStream;

/** Utilidad de interfaz gráfica que centraliza la creación de componentes visuales reutilizables, sin dependencia de la lógica de negocio. */
public final class UiUtil {

    /** Evita instanciación; la clase se utiliza únicamente como helper estático de UI. */
    private UiUtil(){}

    /** Contenedor tipo “tarjeta” estándar para agrupar nodos con padding y estilo consistente. */
    public static VBox card(Node... children){
        VBox box = new VBox(12);
        box.getStyleClass().add("card");
        box.setPadding(new Insets(18));
        box.getChildren().addAll(children);
        return box;
    }

    /** Título principal de sección (nivel H1). */
    public static Label h1(String s){
        Label l = new Label(s);
        l.getStyleClass().add("h1");
        return l;
    }

    /** Subtítulo o encabezado secundario (nivel H2). */
    public static Label h2(String s){
        Label l = new Label(s);
        l.getStyleClass().add("h2");
        return l;
    }

    /** Texto auxiliar o secundario con estilo atenuado. */
    public static Label muted(String s){
        Label l = new Label(s);
        l.getStyleClass().add("muted");
        return l;
    }

    /** Botón principal de acción, estilizado vía CSS. */
    public static Button primary(String s){
        Button b = new Button(s);
        b.getStyleClass().add("btn-primary");
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    /** Botón secundario de acción. */
    public static Button secondary(String s){
        Button b = new Button(s);
        b.getStyleClass().add("btn-secondary");
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    /** Botón de acción crítica o destructiva. */
    public static Button danger(String s){
        Button b = new Button(s);
        b.getStyleClass().add("btn-danger");
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    /** Barra superior genérica con alineación izquierda/derecha y separación flexible. */
    public static HBox topBar(Node left, Node right){
        HBox bar = new HBox(12, left, new Region(), right);
        HBox.setHgrow(bar.getChildren().get(1), Priority.ALWAYS);
        bar.setPadding(new Insets(12, 16, 12, 16));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle(
                "-fx-background-color: #FFF1C1;" +
                        "-fx-border-color: rgba(184,116,26,0.55);" +
                        "-fx-border-width: 0 0 1 0;"
        );
        return bar;
    }

    /** Carga segura de imágenes priorizando classpath (Maven) y usando disco como respaldo. */
    public static ImageView tryLoadLogo(String path, double fit){
        try{
            // 1) Carga desde classpath
            String p = (path != null && path.startsWith("/")) ? path : "/" + path;
            try (InputStream is = UiUtil.class.getResourceAsStream(p)) {
                if (is != null) {
                    Image img = new Image(is);
                    ImageView iv = new ImageView(img);
                    iv.setPreserveRatio(true);
                    iv.setFitWidth(fit);
                    return iv;
                }
            }

            // 2) Fallback: carga directa desde archivo
            File f = new File(path);
            if(!f.exists()) return null;
            Image img = new Image(f.toURI().toString(), true);
            ImageView iv = new ImageView(img);
            iv.setPreserveRatio(true);
            iv.setFitWidth(fit);
            return iv;
        }catch(Exception e){
            return null;
        }
    }

    /** Muestra un mensaje informativo modal al usuario. */
    public static void info(String title, String msg){
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    /** Muestra un mensaje de error modal. */
    public static void error(String title, String msg){
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    /** Solicita confirmación explícita del usuario antes de continuar una acción. */
    public static boolean confirm(String title, String msg){
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        return a.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }
}
