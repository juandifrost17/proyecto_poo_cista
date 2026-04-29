public class PagoServicio extends Transaccion {

    // Cuenta del usuario desde la cual se debita el pago
    private final CuentaBilletera cuenta;

    // Servicio asociado al pago (provee código, nombre y valor oficial)
    private final Servicio servicio;

    /** Transacción de dominio que modela el pago de un servicio, asegurando precondiciones y consistencia entre monto y valor del servicio. */
    public PagoServicio(double monto, String aliasUsuario, CuentaBilletera cuenta, Servicio servicio){
        super(monto, aliasUsuario);
        if(cuenta == null) throw new ExcepcionBase("Cuenta nula.");
        if(servicio == null) throw new ExcepcionBase("Servicio nulo.");
        this.cuenta = cuenta;
        this.servicio = servicio;
    }

    /** Ejecuta el pago debitando el monto, validando previamente que el valor ingresado coincida con el valor oficial del servicio. */
    @Override
    public void ejecutar(){
        // Regla de dominio: el pago se considera válido únicamente si el monto coincide con el valor del servicio.
        if (Math.abs(monto - servicio.getValor()) > 0.000001) {
            throw new ExcepcionBase("El monto no coincide con el valor del servicio.");
        }
        cuenta.debitar(monto);
    }

    /** Representación textual orientada a historial/auditoría, incluyendo servicio y monto aplicado. */
    @Override
    public String toString(){
        return "PagoServicio - Usuario: " + aliasUsuario +
                " - Servicio: " + servicio.getCodigo() +
                " - Monto: " + monto;
    }
}
