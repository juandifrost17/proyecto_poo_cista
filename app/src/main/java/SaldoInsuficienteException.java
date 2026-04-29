/** Excepción de dominio que indica que una operación financiera no puede ejecutarse por falta de saldo suficiente. */
public class SaldoInsuficienteException extends ExcepcionBase {

    /** Inicializa la excepción con un mensaje descriptivo para su propagación y manejo en capas superiores. */
    public SaldoInsuficienteException(String mensaje){
        super(mensaje);
    }
}
