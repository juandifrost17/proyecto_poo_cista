import java.io.*;
import java.util.*;

/** Implementación de repositorio de servicios basada en serialización, utilizada para persistencia simple en archivo local. */
public class RepositorioServiciosSerializable implements IServicioRepositorio {

    // Archivo de persistencia para el catálogo de servicios
    private static final String ARCHIVO = "servicios.dat";

    // Colección en memoria sincronizada con el archivo serializado
    private final List<Servicio> servicios;

    /** Inicializa el repositorio cargando los servicios persistidos, si existen. */
    public RepositorioServiciosSerializable() {
        this.servicios = cargar();
    }

    /** Guarda un servicio y persiste inmediatamente el estado completo del repositorio. */
    @Override
    public void guardar(Servicio servicio) {
        servicios.add(servicio);
        persistir();
    }

    /** Busca un servicio por su código, ignorando mayúsculas/minúsculas. */
    @Override
    public Servicio buscarPorCodigo(String codigo) {
        if (codigo == null) return null;
        String c = codigo.trim();
        for (Servicio s : servicios) {
            if (s.getCodigo().equalsIgnoreCase(c)) return s;
        }
        return null;
    }

    /** Retorna el listado de servicios en modo solo lectura para evitar modificaciones externas. */
    @Override
    public List<Servicio> listarTodos() {
        return Collections.unmodifiableList(servicios);
    }

    // ==========================

    /** Persiste la colección completa de servicios mediante serialización binaria. */
    private void persistir() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO))) {
            oos.writeObject(servicios);
        } catch (IOException e) {
            throw new RuntimeException("Error guardando servicios", e);
        }
    }

    /** Carga los servicios desde el archivo serializado, retornando una lista vacía ante ausencia o error. */
    @SuppressWarnings("unchecked")
    private List<Servicio> cargar() {
        File f = new File(ARCHIVO);
        if (!f.exists()) return new ArrayList<>();

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?>) return (List<Servicio>) obj;
            return new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
