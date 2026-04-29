import java.util.*;

/** Implementación en memoria del repositorio de transacciones, utilizada para almacenamiento temporal y pruebas sin persistencia. */
public class RepositorioTransaccionMemoria implements ITransaccionRepositorio {

    // Colección interna que mantiene el historial de transacciones en orden de inserción
    private final List<Transaccion> transacciones = new ArrayList<>();

    /** Guarda una transacción válida en memoria, asegurando que la referencia no sea nula. */
    @Override
    public void guardar(Transaccion transaccion){
        if(transaccion == null) throw new ExcepcionBase("Transacción nula.");
        transacciones.add(transaccion);
    }

    /** Retorna todas las transacciones registradas, desacopladas de la colección interna. */
    @Override
    public List<Transaccion> listarTodas(){
        return new ArrayList<>(transacciones);
    }

    /** Retorna las transacciones asociadas a un usuario específico, filtrando por alias. */
    @Override
    public List<Transaccion> listarPorAlias(String aliasUsuario){
        if(aliasUsuario == null) return new ArrayList<>();
        String a = aliasUsuario.trim();
        List<Transaccion> res = new ArrayList<>();
        for(Transaccion t : transacciones){
            if(t.getAliasUsuario().equals(a)) res.add(t);
        }
        return res;
    }
}
