/** Abstracción de dominio que representa una transacción financiera, definiendo atributos comunes y el contrato de ejecución. */
public abstract class Transaccion {

    // Monto asociado a la transacción, validado al momento de la construcción
    protected final double monto;

    // Alias del usuario que origina la transacción, utilizado para identificación y trazabilidad
    protected final String aliasUsuario;

    /** Inicializa una transacción válida asegurando invariantes básicas (monto y alias). */
    public Transaccion(double monto, String aliasUsuario){
        Validador.validarMonto(monto);
        Validador.validarAlias(aliasUsuario);
        this.monto = monto;
        this.aliasUsuario = aliasUsuario.trim();
    }

    public double getMonto(){ return monto; }
    public String getAliasUsuario(){ return aliasUsuario; }

    /** Ejecuta la lógica específica de la transacción; la implementación concreta queda a cargo de las subclases. */
    public abstract void ejecutar();

    /** Representación textual genérica para registro e historial de operaciones. */
    @Override
    public String toString(){
        return getClass().getSimpleName() +
                " - Usuario: " + aliasUsuario +
                " - Monto: " + monto;
    }
}
