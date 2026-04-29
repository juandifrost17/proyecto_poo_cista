import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Clase "Helper" (Ayudante) para leer celdas de Apache POI de forma robusta.
 * Se encarga de la conversión de tipos (Excel -> Java) y la limpieza de datos sucios
 * (espacios en blanco, notación científica, formatos de fecha mixtos).
 */
public class LectorCeldasExcel {

    // Herramienta de POI para obtener el valor visual de una celda como String.
    private final DataFormatter formatter = new DataFormatter();

    // Formato de fecha esperado en texto: MM/dd/yyyy (ej. 12/31/2023).
    // 'M/d/uuuu' es flexible: acepta 1/1/2023 y 01/01/2023.
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("M/d/uuuu");

    /**
     * Determina si una fila está visualmente vacía.
     * Excel a veces guarda filas "fantasmas" que tienen formato pero no contenido.
     */
    public boolean filaVacia(Row row) {
        if (row == null) return true;

        short last = row.getLastCellNum();
        if (last < 0) return true;

        // Itera celda por celda para ver si hay ALGO escrito.
        for (int i = 0; i < last; i++) {
            Cell c = row.getCell(i);
            if (c == null || c.getCellType() == CellType.BLANK) continue;

            String v = formatter.formatCellValue(c);
            if (!v.trim().isEmpty()) return false; // Encontró datos, no está vacía.
        }
        return true; // Solo si pasó todo el loop sin encontrar texto.
    }

    // Extrae texto seguro, evitando NullPointerException.
    public String comoTexto(Row row, int col) {
        if (row == null) return "";
        Cell cell = row.getCell(col);
        if (cell == null) return "";
        return formatter.formatCellValue(cell).trim();
    }

    // Parsea números decimales, normalizando comas por puntos.
    public double comoNumero(Row row, int col) {
        String s = comoTexto(row, col);
        if (s.isEmpty()) throw new ExcepcionBase("Falta número en columna " + (col + 1));
        try {
            return Double.parseDouble(s.replace(",", "."));
        } catch (Exception e) {
            throw new ExcepcionBase("Número inválido en columna " + (col + 1) + ": " + s);
        }
    }

    /**
     * Intenta leer una fecha de Excel.
     * Estrategia Híbrida:
     * 1. Si la celda es tipo FECHA real de Excel, usa la API nativa.
     * 2. Si la celda es TEXTO, intenta parsear el String.
     */
    public LocalDate comoFechaExcel(Row row, int col) {
        if (row == null) return null;
        Cell cell = row.getCell(col);
        if (cell == null) return null;

        // Caso 1: Fecha real de Excel (numérica formateada).
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate();
        }

        // Caso 2: Texto plano (el usuario escribió "01/01/2023" con comillas o apóstrofe).
        String s = formatter.formatCellValue(cell).trim();
        if (s.isEmpty()) return null;

        try {
            return LocalDate.parse(s, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new ExcepcionBase(
                    "Fecha inválida en columna " + (col + 1) + ": " + s +
                            " (formato esperado MM/dd/yyyy)"
            );
        }
    }

    /**
     * Limpia y extrae números de teléfono desde Excel.
     * Soluciona el problema crítico de la NOTACIÓN CIENTÍFICA (ej. 5.93E+11).
     */
    public String comoTelefono(Row row, int col) {
        if (row == null) return "";
        Cell cell = row.getCell(col);
        if (cell == null) return "";

        String raw = formatter.formatCellValue(cell).trim();
        if (raw.isEmpty()) return "";

        boolean tienePlus = raw.startsWith("+");

        // Caso: Excel trata el teléfono como número gigante (Double).
        // Se usa BigDecimal para convertirlo a texto plano sin perder precisión ni usar "E".
        if (cell.getCellType() == CellType.NUMERIC && !DateUtil.isCellDateFormatted(cell)) {
            try {
                BigDecimal bd = BigDecimal.valueOf(cell.getNumericCellValue())
                        .setScale(0, RoundingMode.HALF_UP);
                raw = bd.toPlainString();
            } catch (Exception ignored) {
                // Si falla, seguimos intentando limpiar 'raw' como texto abajo.
            }
        } else if (raw.toUpperCase().contains("E")) {
            // Caso: Es Texto pero ya viene escrito como científico ("5.93E+11").
            try {
                BigDecimal bd = new BigDecimal(raw.replace("+", ""))
                        .setScale(0, RoundingMode.HALF_UP);
                raw = bd.toPlainString();
            } catch (Exception ignored) {
            }
        }

        // Regex: Elimina todo lo que NO sea dígito (guiones, paréntesis, espacios).
        String soloDigitos = raw.replaceAll("\\D", "");
        if (soloDigitos.isEmpty()) return "";

        // Reconstruye el formato, manteniendo el '+' solo si existía originalmente.
        return (tienePlus ? "+" : "") + soloDigitos;
    }

    /* =========================
       Utilidades estáticas para reutilizar en CSV
       ========================= */

    /**
     * Versión estática de la limpieza de teléfonos para usar en ImportadorCsvBilletera.
     * Permite mantener consistencia lógica entre importación Excel y CSV.
     */
    public static String parseTelefono(String raw) {
        if (raw == null) return "";
        raw = raw.trim();
        if (raw.isEmpty()) return "";

        boolean tienePlus = raw.startsWith("+");

        String tmp = raw;
        // Manejo de notación científica en strings.
        if (tmp.toUpperCase().contains("E")) {
            try {
                BigDecimal bd = new BigDecimal(tmp.replace("+", ""))
                        .setScale(0, RoundingMode.HALF_UP);
                tmp = bd.toPlainString();
            } catch (Exception ignored) {
            }
        }

        String soloDigitos = tmp.replaceAll("\\D", "");
        if (soloDigitos.isEmpty()) return "";
        return (tienePlus ? "+" : "") + soloDigitos;
    }

    /**
     * Versión estática para parseo de fechas en CSV.
     * Soporta fallback: intenta formato US (MM/dd/yyyy) y luego formato ISO (yyyy-MM-dd).
     */
    public static LocalDate parseFecha(String raw) {
        if (raw == null) return null;
        raw = raw.trim();
        if (raw.isEmpty()) return null;

        // Intento 1: Formato americano (Excel por defecto).
        try {
            return LocalDate.parse(raw, FORMATO_FECHA);
        } catch (DateTimeParseException ignored) {
        }

        // Intento 2: Formato estándar ISO-8601 (Base de datos / HTML5).
        try {
            return LocalDate.parse(raw);
        } catch (DateTimeParseException e) {
            throw new ExcepcionBase("Fecha inválida: " + raw + " (formatos: MM/dd/yyyy o yyyy-MM-dd)");
        }
    }
}