import java.util.List;

// Interfaz que abstrae el acceso a datos para la entidad 'Servicio'.
// Permite que la aplicación cambie de almacenamiento (ej. de Memoria a Base de Datos)
// simplemente cambiando la implementación de esta interfaz, sin tocar el resto del código.
public interface IServicioRepositorio {

    /**
     * Guarda un servicio en el almacenamiento.
     * Si no existe, lo crea. Si ya existe, podría sobrescribirlo (dependiendo de la implementación).
     * @param servicio El objeto a persistir.
     */
    void guardar(Servicio servicio);

    /**
     * Recupera un servicio específico buscando por su ID único (Código).
     * @param codigo Identificador del servicio (ej. "LUZ001").
     * @return El objeto Servicio encontrado, o null si no existe.
     */
    Servicio buscarPorCodigo(String codigo);

    /**
     * Devuelve el catálogo completo de servicios disponibles para pagar.
     * @return Una lista con todos los servicios registrados.
     */
    List<Servicio> listarTodos();
}