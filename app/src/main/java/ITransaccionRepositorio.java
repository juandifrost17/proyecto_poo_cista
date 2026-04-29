import java.util.List;

// Interfaz que abstrae el acceso al registro histórico de operaciones.
// Gestiona el "Log" de auditoría de la aplicación (Depósitos, Pagos, Transferencias).
public interface ITransaccionRepositorio {

    /**
     * Registra una nueva transacción en el sistema.
     * Es fundamental para mantener la consistencia y el rastro del dinero.
     * @param transaccion El objeto transacción ya ejecutado y con fecha asignada.
     */
    void guardar(Transaccion transaccion);

    /**
     * Recupera el historial completo de todas las operaciones del sistema.
     * Usado principalmente por el Administrador para auditoría global.
     * @return Lista de todas las transacciones ordenadas (según implementación).
     */
    List<Transaccion> listarTodas();

    /**
     * Recupera el historial filtrado para un usuario específico.
     * Usado en el Dashboard del Usuario para mostrar "Mis Movimientos".
     * @param aliasUsuario El identificador del usuario (Username).
     * @return Lista de transacciones donde el usuario fue el iniciador.
     */
    List<Transaccion> listarPorAlias(String aliasUsuario);
}