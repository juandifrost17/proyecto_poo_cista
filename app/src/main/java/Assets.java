public final class Assets {

    // Constructor privado: Evita que se instancie la clase (new Assets()).
    // No tiene sentido crear objetos de esta clase porque solo sirve para agrupar constantes estáticas.
    private Assets(){}

    // Ruta a la Hoja de Estilos principal.
    // Al estar centralizada, si cambiamos el nombre del CSS, solo lo actualizamos aquí.
    public static final String CSS = "/cista.css";

    // Rutas de las imágenes (Logotipos).
    // Nota: Las rutas empiezan con "/" para indicar que están en la raíz del Classpath (carpeta resources).
    public static final String LOGO_FULL = "/cista_logo_full.png";
    public static final String LOGO_V2   = "/cista_logo_V2.png";
    public static final String LOGO_V4   = "/cista_logo_V4.png"; // Usado en las barras superiores.

    // Iconografía de la interfaz (ej. Lupa para los buscadores).
    public static final String ICON_SEARCH = "/lupa_cista.png";
}