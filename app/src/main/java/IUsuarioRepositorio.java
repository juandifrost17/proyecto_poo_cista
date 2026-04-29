import java.util.List;

// Interfaz que abstrae las operaciones de base de datos relacionadas con los Usuarios.
// Define QUÉ se puede hacer con los datos de usuario, sin especificar CÓMO se hace.
public interface IUsuarioRepositorio {

    /**
     * Guarda o actualiza la información de un usuario.
     * Si el usuario es nuevo, lo registra. Si ya existe, actualiza sus datos (ej. saldo).
     * @param usuario El objeto usuario a persistir.
     */
    void guardar(Usuario usuario);

    /**
     * Busca un usuario por su identificador único (Alias/Username).
     * Es el método principal utilizado durante el proceso de Login.
     * @param alias El nombre de usuario a buscar.
     * @return El objeto Usuario encontrado, o null si no existe.
     */
    Usuario buscarPorAlias(String alias);

    /**
     * Obtiene la lista completa de usuarios registrados en el sistema.
     * Utilizado principalmente por el Panel de Administrador para la gestión de usuarios.
     * @return Lista de todos los usuarios.
     */
    List<Usuario> listarTodos();
}