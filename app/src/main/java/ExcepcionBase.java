// Clase padre para todas las excepciones de lógica de negocio de la aplicación.
// Extiende RuntimeException (Unchecked Exception) para simplificar el código,
// evitando la necesidad de declarar "throws" en cada método de las interfaces.
public class ExcepcionBase extends RuntimeException {

    // Constructor estándar que recibe el mensaje de error descriptivo.
    public ExcepcionBase(String mensaje){
        super(mensaje); // Pasa el mensaje a la clase padre (Throwable) para que pueda ser recuperado con getMessage().
    }
}