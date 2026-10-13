import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class EdzesAdat {
    private LocalDate datum;
    private int hetiNapokSzama;
    private String edzesFelosztas;
    private String gyakorlat;
    private String szett;
    private String ismetlesSzam;
    private int cardioLepesek;

    public EdzesAdat(String datumStr, int hetiNapokSzama, String edzesFelosztas, String gyakorlat, String szett, String ismetlesSzam, int cardioLepesek) {
        try {
            if (datumStr != null && !datumStr.trim().isEmpty()) {
                this.datum = LocalDate.parse(datumStr.trim());
            } else {
                this.datum = LocalDate.now();
            }
        } catch (DateTimeParseException e) {
            this.datum = LocalDate.now();
        }

        this.hetiNapokSzama = hetiNapokSzama;
        this.edzesFelosztas = edzesFelosztas;
        this.gyakorlat = gyakorlat;
        this.szett = szett;
        this.ismetlesSzam = ismetlesSzam;
        this.cardioLepesek = cardioLepesek;
    }

    public String toCsvString() {
        return datum + ";" + hetiNapokSzama + ";" + edzesFelosztas + ";" + gyakorlat + ";" + szett + ";" + ismetlesSzam + ";" + cardioLepesek;
    }

    @Override
    public String toString() {
        return datum + " | " + hetiNapokSzama + " napos | " + edzesFelosztas + " | Gyakorlat: " + gyakorlat + " | Szett: " + szett + " | Ism: " + ismetlesSzam + " | Kardió: " + cardioLepesek + " lépés";
    }
}