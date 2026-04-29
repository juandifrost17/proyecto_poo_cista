import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.InputStream;
import java.time.LocalDate;

/**
 * Estrategia de importación que lee archivos de Microsoft Excel (.xlsx).
 * Utiliza Apache POI para iterar sobre libros, hojas, filas y celdas.
 */
public class ImportadorExcelBilletera implements IImportadorExcel {

    private final IUsuarioRepositorio usuarioRepo;
    private final IServicioRepositorio servicioRepo;

    // Helper para abstraer la complejidad de leer celdas (Tipos numéricos vs String, fechas, etc.)
    private final LectorCeldasExcel lector = new LectorCeldasExcel();

    public ImportadorExcelBilletera(IUsuarioRepositorio usuarioRepo, IServicioRepositorio servicioRepo){
        this.usuarioRepo = usuarioRepo;
        this.servicioRepo = servicioRepo;
    }

    @Override
    public ResultadoImportacion importar(String rutaExcel) {
        // Try-with-resources: Asegura que el archivo y el Workbook se cierren
        // automáticamente al terminar, liberando memoria y handles del sistema operativo.
        try (InputStream in = new FileInputStream(rutaExcel);
             Workbook wb = new XSSFWorkbook(in)) {

            // Búsqueda flexible de hojas: Intenta por nombre ("usuarios", "servicios").
            Sheet shUsuarios = hojaPorNombre(wb, "usuarios");
            Sheet shServicios = hojaPorNombre(wb, "servicios");

            // Fallback: Si no encuentra por nombre, asume que la Hoja 1 es Usuarios y la Hoja 2 es Servicios.
            if (shUsuarios == null && wb.getNumberOfSheets() >= 1) shUsuarios = wb.getSheetAt(0);
            if (shServicios == null && wb.getNumberOfSheets() >= 2) shServicios = wb.getSheetAt(1);

            // Validación estructural básica.
            if (shUsuarios == null) throw new ExcepcionBase("No existe hoja 'usuarios'.");
            if (shServicios == null) throw new ExcepcionBase("No existe hoja 'servicios'.");

            ResultadoImportacion res = new ResultadoImportacion();

            // Delegación del procesamiento de cada hoja.
            cargarUsuarios(shUsuarios, res);
            cargarServicios(shServicios, res);

            return res;

        } catch (Exception e) {
            // Propagación de errores controlada.
            if (e instanceof ExcepcionBase) throw (ExcepcionBase) e;
            throw new ExcepcionBase("Error importando Excel: " + e.getMessage());
        }
    }

    private void cargarUsuarios(Sheet sheet, ResultadoImportacion res) {
        // Itera desde la fila 1 (la 0 suele ser cabecera).
        for (int r = sheet.getFirstRowNum() + 1; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (lector.filaVacia(row)) continue;

            int filaHumana = r + 1; // Para mensajes de error amigables (Excel empieza en 1, Java en 0).

            // Extracción de datos usando el helper 'lector'.
            String nombre = lector.comoTexto(row, 0);
            String apellido = lector.comoTexto(row, 1);
            String cedula = lector.comoTexto(row, 2);
            String alias = lector.comoTexto(row, 3);
            String email = lector.comoTexto(row, 4);
            String contrasena = lector.comoTexto(row, 5);
            LocalDate fn = lector.comoFechaExcel(row, 6);

            // Caso especial: Teléfonos en Excel suelen guardarse como números (ej. 5.93E+11).
            // El lector se encarga de convertirlos a String plano "5939..." sin notación científica.
            String telefono = lector.comoTelefono(row, 7);

            // Validaciones de integridad.
            if (fn == null) throw new ExcepcionBase("Fecha de nacimiento inválida (fila " + filaHumana + ").");

            if (usuarioRepo.buscarPorAlias(alias) != null)
                throw new AliasDuplicadoException("Alias duplicado: " + alias + " (fila " + filaHumana + ")");

            // Persistencia.
            Usuario u = new Usuario(nombre, apellido, cedula, alias, email, contrasena, fn, telefono);
            usuarioRepo.guardar(u);
            res.sumarUsuario();
        }
    }

    private void cargarServicios(Sheet sheet, ResultadoImportacion res) {
        // Columnas esperadas: 0 codigo, 1 nombre, 2 valor.
        for (int r = sheet.getFirstRowNum() + 1; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (lector.filaVacia(row)) continue;

            int filaHumana = r + 1;

            String codigo = lector.comoTexto(row, 0);
            String nombre = lector.comoTexto(row, 1);
            double valor = lector.comoNumero(row, 2);

            // Validación de unicidad de código de servicio.
            if (servicioRepo.buscarPorCodigo(codigo) != null)
                throw new ExcepcionBase("Código duplicado: " + codigo + " (fila " + filaHumana + ")");

            Servicio s = new Servicio(codigo, nombre, valor);
            servicioRepo.guardar(s);
            res.sumarServicio();
        }
    }

    // Utilidad para buscar hojas ignorando mayúsculas/minúsculas.
    private Sheet hojaPorNombre(Workbook wb, String nombre){
        for(int i=0;i<wb.getNumberOfSheets();i++){
            Sheet s = wb.getSheetAt(i);
            if(s.getSheetName()!=null && s.getSheetName().trim().equalsIgnoreCase(nombre)){
                return s;
            }
        }
        return null;
    }
}