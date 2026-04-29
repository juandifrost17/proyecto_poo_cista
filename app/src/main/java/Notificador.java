public interface Notificador {

    /** Contrato de notificación que define el punto de extensión para distintos mecanismos
     *  de aviso al usuario (consola, email, UI, etc.), permitiendo cumplir DIP al desacoplar
     *  la lógica de negocio de la implementación concreta. */
    void notificar(Usuario usuario, String mensaje);
}

