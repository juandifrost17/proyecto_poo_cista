/** Excepción específica que indica que el usuario solicitado no existe o no pudo ser localizado en el sistema. */
public class UsuarioNoEncontradoException extends ExcepcionBase {

    /** Inicializa la excepción con un mensaje descriptivo para su manejo en capas superiores. */
    public UsuarioNoEncontradoException(String mensaje){
        super(mensaje);
    }
}

