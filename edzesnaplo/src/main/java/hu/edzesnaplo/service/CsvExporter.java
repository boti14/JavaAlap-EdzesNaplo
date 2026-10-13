package hu.edzesnaplo.service;

import hu.edzesnaplo.model.Edzes;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Az edzések exportálása CSV fájlba (lokális fájlkezelés). */
public final class CsvExporter {

    private CsvExporter() {
    }

    public static void exportEdzesek(List<Edzes> edzesek, Path cel) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(cel, StandardCharsets.UTF_8)) {
            w.write("datum;idotartam_perc;megjegyzes");
            w.newLine();
            for (Edzes e : edzesek) {
                w.write(e.getDatum() + ";" + e.getIdotartamPerc() + ";" + escape(e.getMegjegyzes()));
                w.newLine();
            }
        }
    }

    private static String escape(String s) {
        if (s == null) {
            return "";
        }
        String tiszta = s.replace("\"", "\"\"").replace("\n", " ").replace("\r", " ");
        return tiszta.contains(";") || tiszta.contains("\"") ? "\"" + tiszta + "\"" : tiszta;
    }
}
