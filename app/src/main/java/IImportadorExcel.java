// Interfaz que estandariza la operación de importación masiva de datos.
// Sigue el Principio de Inversión de Dependencias (DIP): las clases de alto nivel
// (como ModoAdmin) dependen de esta abstracción, no de la implementación concreta (Apache POI).
public interface IImportadorExcel {

    /**
     * Procesa un archivo Excel ubicado en la ruta especificada.
     * @param rutaExcel Ruta absoluta del archivo en el sistema de archivos.
     * @return Un objeto ResultadoImportacion con el conteo de registros exitosos y fallidos.
     */
    ResultadoImportacion importar(String rutaExcel);
}