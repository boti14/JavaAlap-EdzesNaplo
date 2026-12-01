import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EdzesAlkalom {
    private static final DateTimeFormatter PONTOS_DATUM = DateTimeFormatter.ofPattern("yyyy.MM.dd");

    private int id;
    private LocalDate datum;
    private String felosztas;
    private List<GyakorlatTetel> gyakorlatok;

    public EdzesAlkalom(String datumStr, String felosztas, List<GyakorlatTetel> gyakorlatok) {
        this(-1, datumStr, felosztas, gyakorlatok);
    }

    public EdzesAlkalom(int id, String datumStr, String felosztas, List<GyakorlatTetel> gyakorlatok) {
        this.id = id;
        this.datum = datumFeldolgozas(datumStr);
        this.felosztas = (felosztas == null) ? "" : felosztas.trim();
        this.gyakorlatok = (gyakorlatok == null) ? new ArrayList<>() : new ArrayList<>(gyakorlatok);
    }

    public static LocalDate datumFeldolgozas(String datumStr) {
        if (datumStr == null || datumStr.trim().isEmpty()) {
            return LocalDate.now();
        }
        String tisztitott = datumStr.trim();
        try {
            return LocalDate.parse(tisztitott);
        } catch (DateTimeParseException e1) {
            try {
                return LocalDate.parse(tisztitott, PONTOS_DATUM);
            } catch (DateTimeParseException e2) {
                return LocalDate.now();
            }
        }
    }

    public int getId() {
        return id;
    }

    public LocalDate getDatum() {
        return datum;
    }

    public String getFelosztas() {
        return felosztas;
    }

    public List<GyakorlatTetel> getGyakorlatok() {
        return Collections.unmodifiableList(gyakorlatok);
    }

    @Override
    public String toString() {
        String fejlec = datum + (felosztas.isEmpty() ? "" : " - " + felosztas);
        if (gyakorlatok.isEmpty()) {
            return fejlec + " (nincs gyakorlat)";
        }
        StringBuilder sb = new StringBuilder(fejlec + " | ");
        for (int i = 0; i < gyakorlatok.size(); i++) {
            if (i > 0) {
                sb.append(" ; ");
            }
            sb.append(gyakorlatok.get(i));
        }
        return sb.toString();
    }
}