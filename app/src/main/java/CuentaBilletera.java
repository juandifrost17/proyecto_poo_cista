import java.io.Serializable;

// Clase que modela el estado financiero del usuario.
// Implementa Serializable para permitir que el estado de la cuenta se guarde en disco (persistencia).
public class CuentaBilletera implements Serializable {

    // El saldo es privado para evitar modificaciones directas externas (ej. cuenta.saldo = 1000000).
    // Solo se puede alterar mediante los métodos públicos.
    private double saldo = 0.0;

    // Getter de solo lectura.
    public double getSaldo(){ return saldo; }

    /**
     * Aumenta el saldo de la cuenta (Depósitos, recibir transferencias).
     */
    public void acreditar(double monto){
        // Programación defensiva: Valida que el monto no sea negativo ni cero.
        Validador.validarMonto(monto);
        saldo += monto;
    }

    /**
     * Disminuye el saldo de la cuenta (Retiros, pagos, transferencias salientes).
     */
    public void debitar(double monto){
        // 1. Validar que el monto sea positivo.
        Validador.validarMonto(monto);

        // 2. Regla de Negocio: No se permite sobregiro (saldo negativo).
        if(monto > saldo) {
            throw new SaldoInsuficienteException("Saldo insuficiente.");
        }
        saldo -= monto;
    }
}