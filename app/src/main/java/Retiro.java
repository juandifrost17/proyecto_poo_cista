/** Transacción de dominio que representa un retiro de fondos desde la cuenta del usuario. */
public class Retiro extends Transaccion {

    // Cuenta desde la cual se debita el monto solicitado
    private final CuentaBilletera origen;

    /** Construye un retiro válido verificando la existencia de la cuenta origen y las invariantes heredadas. */
    public Retiro(double monto, String aliasUsuario, CuentaBilletera origen){
        super(monto, aliasUsuario);
        if(origen == null) throw new ExcepcionBase("Cuenta origen nula.");
        this.origen = origen;
    }

    /** Ejecuta el retiro debitando el monto de la cuenta origen; la persistencia y notificación se gestionan externamente. */
    @Override
    public void ejecutar(){
        origen.debitar(monto);
    }
}
