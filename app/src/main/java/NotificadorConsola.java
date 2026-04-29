public class NotificadorConsola implements Notificador {

    /** Implementación concreta de Notificador que envía mensajes al usuario mediante la salida estándar,
     *  desacoplando el mecanismo de notificación de la lógica de negocio (DIP). */
    @Override
    public void notificar(Usuario usuario, String mensaje){
        System.out.println("[NOTIFICACIÓN] " + usuario.getAlias() + ": " + mensaje);
    }
}
