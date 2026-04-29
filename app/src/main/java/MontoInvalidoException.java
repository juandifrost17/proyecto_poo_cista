/**
 * Excepción personalizada para representar errores relacionados con dinero.
 * Se lanza cuando se intenta operar con montos negativos o cero en contextos
 * donde no está permitido (ej. depositar -50 dólares).
 */
public class MontoInvalidoException extends ExcepcionBase {

    /**
     * Constructor único.
     * @param mensaje El detalle del error (ej. "El monto debe ser mayor a 0").
     */
    public MontoInvalidoException(String mensaje){
        // Pasa el mensaje a la clase padre (ExcepcionBase -> RuntimeException)
        // para que pueda ser recuperado con e.getMessage().
        super(mensaje);
    }
}