/** Objeto de resultado que encapsula métricas de una operación de importación, separando el conteo de éxitos y fallos de la lógica de carga. */
public class ResultadoImportacion {

    // Contadores de entidades procesadas durante la importación
    private int usuariosCargados;
    private int serviciosCargados;
    private int usuariosFallidos;
    private int serviciosFallidos;

    /** Incrementa el contador de usuarios importados correctamente. */
    public void sumarUsuario(){ usuariosCargados++; }

    /** Incrementa el contador de servicios importados correctamente. */
    public void sumarServicio(){ serviciosCargados++; }

    /** Incrementa el contador de usuarios que fallaron durante la importación. */
    public void sumarUsuarioFallido(){ usuariosFallidos++; }

    /** Incrementa el contador de servicios que fallaron durante la importación. */
    public void sumarServicioFallido(){ serviciosFallidos++; }

    public int getUsuariosCargados(){ return usuariosCargados; }
    public int getServiciosCargados(){ return serviciosCargados; }
    public int getUsuariosFallidos(){ return usuariosFallidos; }
    public int getServiciosFallidos(){ return serviciosFallidos; }
}
