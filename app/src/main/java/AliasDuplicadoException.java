// Excepción de dominio específica para validar la unicidad del Alias (Username).
// Se lanza cuando se intenta registrar o actualizar un usuario con un alias que ya pertenece a otro.
public class AliasDuplicadoException extends ExcepcionBase {

    // Constructor que propaga el mensaje de error hacia la clase padre.
    public AliasDuplicadoException(String mensaje){
        super(mensaje);
    }
}