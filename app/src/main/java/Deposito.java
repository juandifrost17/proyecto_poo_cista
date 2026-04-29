// Clase que representa una transacción de ingreso de fondos (Cargar Saldo).
public class Deposito extends Transaccion {

    // Referencia a la cuenta que recibirá el dinero.
    // Es 'final' para garantizar la inmutabilidad de la transacción una vez creada.
    private final CuentaBilletera destino;

    public Deposito(double monto, String aliasUsuario, CuentaBilletera destino){
        super(monto, aliasUsuario); // Inicializa ID, fecha y monto base.

        // Validación: No se puede depositar en una cuenta inexistente.
        if(destino == null) throw new ExcepcionBase("Cuenta destino nula.");

        this.destino = destino;
    }

    @Override
    public void ejecutar(){
        // Lógica específica del Depósito:
        // Invoca el método 'acreditar' de la cuenta, que suma el monto al saldo 
        // y realiza las validaciones de valores positivos.
        destino.acreditar(monto);
    }

    // Nota: Al no sobrescribir toString(), usará el de la clase padre o Object, 
    // aunque generalmente es buena práctica sobrescribirlo para logs (como se hizo en PagoServicio).
}