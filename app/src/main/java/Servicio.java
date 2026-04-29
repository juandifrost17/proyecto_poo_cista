import java.io.Serializable;

/** Entidad de dominio que representa un servicio pagable dentro del sistema, con validación de invariantes y soporte de serialización. */
public class Servicio implements Serializable {
    private static final long serialVersionUID = 1L;

    // Identificadores y valor económico del servicio
    private final String codigo;
    private final String nombre;
    private final double valor;

    /** Construye un servicio válido aplicando reglas de validación antes de fijar su estado. */
    public Servicio(String codigo, String nombre, double valor){
        Validador.validarCodigoServicio(codigo);
        Validador.validarNombreServicio(nombre);
        Validador.validarValorServicio(valor);

        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
        this.valor = valor;
    }

    public String getCodigo(){ return codigo; }
    public String getNombre(){ return nombre; }
    public double getValor(){ return valor; }

    /** Representación textual del servicio para listados y selección en la interfaz. */
    @Override
    public String toString(){
        return codigo + " - " + nombre + " - $" + valor;
    }
}
