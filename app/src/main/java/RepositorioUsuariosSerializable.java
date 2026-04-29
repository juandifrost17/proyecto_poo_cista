import java.io.*;
import java.util.*;

/** Implementación de repositorio de usuarios basada en serialización, destinada a persistencia simple en archivo. */
public class RepositorioUsuariosSerializable implements IUsuarioRepositorio {

    // Archivo de almacenamiento local para la persistencia de usuarios
    private static final String ARCHIVO = "usuarios.dat";

    // Colección en memoria sincronizada con el archivo serializado
    private final List<Usuario> usuarios;

    /** Inicializa el repositorio cargando los datos persistidos, si existen. */
    public RepositorioUsuariosSerializable() {
        this.usuarios = cargar();
    }

    /** Guarda un usuario y persiste inmediatamente el estado completo del repositorio. */
    @Override
    public void guardar(Usuario usuario) {
        usuarios.add(usuario);
        persistir();
    }

    /** Busca un usuario por alias, ignorando mayúsculas/minúsculas. */
    @Override
    public Usuario buscarPorAlias(String alias) {
        if (alias == null) return null;
        String a = alias.trim();
        for (Usuario u : usuarios) {
            if (u.getAlias().equalsIgnoreCase(a)) return u;
        }
        return null;
    }

    /** Retorna la lista de usuarios en modo solo lectura para evitar modificaciones externas. */
    @Override
    public List<Usuario> listarTodos() {
        return Collections.unmodifiableList(usuarios);
    }

    // ==========================

    /** Persiste la colección completa de usuarios mediante serialización binaria. */
    private void persistir() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO))) {
            oos.writeObject(usuarios);
        } catch (IOException e) {
            throw new RuntimeException("Error guardando usuarios", e);
        }
    }

    /** Carga los usuarios desde el archivo serializado, retornando una lista vacía si no existe o falla la lectura. */
    @SuppressWarnings("unchecked")
    private List<Usuario> cargar() {
        File f = new File(ARCHIVO);
        if (!f.exists()) return new ArrayList<>();

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?>) return (List<Usuario>) obj;
            return new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
