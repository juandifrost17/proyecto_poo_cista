public class Transferencia extends Transaccion {

    // Cuentas involucradas en la operación (origen se debita y destino se acredita)
    private final CuentaBilletera origen;
    private final CuentaBilletera destino;

    // Alias del destinatario, usado para trazabilidad y presentación en historial
    private final String aliasDestino;

    /** Transacción de dominio que modela una transferencia entre cuentas, validando precondiciones e invariantes antes de permitir su ejecución. */
    public Transferencia(double monto, String aliasUsuario, CuentaBilletera origen,
                         CuentaBilletera destino, String aliasDestino){
        super(monto, aliasUsuario);
        if(origen == null) throw new ExcepcionBase("Cuenta origen nula.");
        if(destino == null) throw new ExcepcionBase("Cuenta destino nula.");
        Validador.validarAlias(aliasDestino);
        if(aliasUsuario.trim().equalsIgnoreCase(aliasDestino.trim()))
            throw new ExcepcionBase("No puedes transferirte a ti mismo.");

        this.origen = origen;
        this.destino = destino;
        this.aliasDestino = aliasDestino.trim();
    }

    /** Ejecuta la operación debitando en origen y acreditando en destino; no realiza persistencia ni interacción con UI. */
    @Override
    public void ejecutar(){
        origen.debitar(monto);
        destino.acreditar(monto);
    }

    /** Representación textual orientada a historial/auditoría en la interfaz. */
    @Override
    public String toString(){
        return "Transferencia - Origen: " + aliasUsuario + " - Destino: " + aliasDestino + " - Monto: " + monto;
    }
}
