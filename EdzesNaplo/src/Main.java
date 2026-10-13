import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 1. Csinálunk egy listát, amiben gyűjtjük az edzéseket
        List<EdzesAdat> edzesLista = new ArrayList<>();

        // 2. Létrehozzuk a példa edzésadatot, amit küldtetek
        // (heti 4 nap, upper/lower, gyakorlat, szett, ismétlés, kardió lépés)
        EdzesAdat elsoEdzes = new EdzesAdat(4, "upper/lower", "mellbol nyomas", "2 bukasig", "10", 10000);

        // Hozzáadjuk a listához
        edzesLista.add(elsoEdzes);

        // 3. Kiíratjuk konzolra, hogy lássuk, működik-e
        System.out.println("Edzés hozzáadva: " + elsoEdzes);

        // 4. Mentsük el egy lokális fájlba!
        String fajlNev = "edzesnaplo.txt";

        try (PrintWriter writer = new PrintWriter(new FileWriter(fajlNev))) {
            for (EdzesAdat edzes : edzesLista) {
                writer.println(edzes.toString());
            }
            System.out.println("Sikeres mentés ide: " + fajlNev);
        } catch (IOException e) {
            System.out.println("Hiba történt a fájl mentésekor: " + e.getMessage());
        }
    }
}