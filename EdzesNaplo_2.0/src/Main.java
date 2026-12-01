import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        String fajlNev = "edzesnaplo.txt";
        List<EdzesAdat> edzesLista = new ArrayList<>();

        // 1. ELŐSZÖR: Ha létezik a fájl, beolvassuk a korábbi edzéseket
        beolvasFajlbol(fajlNev, edzesLista);

        // 2. Létrehozzuk az új edzéseket (dátum, heti nap, felosztas, gyakorlat, szett, ism, kardió)
        // Ha az első paraméter üres (""), akkor automatikusan a mai napot veszi fel!
        EdzesAdat masodikEdzes = new EdzesAdat("2026-06-06", 4, "upper/lower", "labtolas", "3 sorozat", "12", 8000);
        EdzesAdat harmadikEdzes = new EdzesAdat("", 4, "upper/lower", "huzas csigara", "4 sorozat", "10", 9500);

        // Hozzáadjuk a listához
        edzesLista.add(masodikEdzes);
        edzesLista.add(harmadikEdzes);

        // 3. MENTÉS: Hozzáadjuk a fájlhoz az újakat (true = hozzáfűzés a meglévőhöz)
        try (PrintWriter writer = new PrintWriter(new FileWriter(fajlNev, true))) {
            writer.println(masodikEdzes.toCsvString());
            writer.println(harmadikEdzes.toCsvString());
            System.out.println("Új edzések sikeresen mentve!");
        } catch (IOException e) {
            System.out.println("Hiba a mentéskor: " + e.getMessage());
        }

        // 4. LISTÁZÁS: Írjuk ki az összes edzést a konzolra
        System.out.println("\n--- AZ EDZÉSEK LISTÁJA A RENDSZERBEN ---");
        for (EdzesAdat edzes : edzesLista) {
            System.out.println(edzes);
        }
    }

    // Segédmetódus a fájl beolvasására
    private static void beolvasFajlbol(String fajlNev, List<EdzesAdat> lista) {
        File file = new File(fajlNev);
        if (!file.exists()) {
            return; // Ha még nincs ilyen fájl, nem csinálunk semmit
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String sor;
            while ((sor = reader.readLine()) != null) {
                String[] adatok = sor.split(";");
                if (adatok.length >= 7) {
                    String datumStr = adatok[0];
                    int hetiNap = Integer.parseInt(adatok[1]);
                    String felosztas = adatok[2];
                    String gyakorlat = adatok[3];
                    String szett = adatok[4];
                    String ismetles = adatok[5];
                    int lepes = Integer.parseInt(adatok[6]);

                    EdzesAdat regiEdzes = new EdzesAdat(datumStr, hetiNap, felosztas, gyakorlat, szett, ismetles, lepes);
                    lista.add(regiEdzes);
                }
            }
            System.out.println("Korábbi adatok betöltve a fájrból. Összesen: " + lista.size() + " db edzés.");
        } catch (IOException e) {
            System.out.println("Hiba a fájl olvasásakor: " + e.getMessage());
        }
    }
}