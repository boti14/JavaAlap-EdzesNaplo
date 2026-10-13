import java.time.LocalDate;

public class EdzesAdat {
    private LocalDate datum;
    private int hetiNapokSzama;
    private String edzesFelosztas;
    private String gyakorlat;
    private String szett;
    private String ismetlesSzam;
    private int cardioLepesek;

    public EdzesAdat(int hetiNapokSzama, String edzesFelosztas, String gyakorlat, String szett, String ismetlesSzam, int cardioLepesek) {
        this.datum = LocalDate.now();
        this.hetiNapokSzama = hetiNapokSzama;
        this.edzesFelosztas = edzesFelosztas;
        this.gyakorlat = gyakorlat;
        this.szett = szett;
        this.ismetlesSzam = ismetlesSzam;
        this.cardioLepesek = cardioLepesek;
    }

    @Override
    public String toString() {
        return datum + " | " + hetiNapokSzama + " nap | " + edzesFelosztas + " | " + gyakorlat + " | " + szett + " | " + ismetlesSzam + " ismétlés | " + cardioLepesek + " lépés";
    }
}
