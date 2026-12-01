package util;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * Writes rows to a CSV file that opens directly in Excel.
 * A comma inside a value is protected by wrapping the value in quotes.
 */
public final class CsvUtil {

    private CsvUtil() {
    }

    /**
     * @param filePath where to write
     * @param rows     first row is the header, the rest are data rows
     */
    public static void export(String filePath, List<String[]> rows) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            for (String[] row : rows) {
                StringBuilder line = new StringBuilder();
                for (int i = 0; i < row.length; i++) {
                    if (i > 0) {
                        line.append(',');
                    }
                    line.append(escape(row[i]));
                }
                line.append("\r\n");
                writer.write(line.toString());
            }
        }
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
