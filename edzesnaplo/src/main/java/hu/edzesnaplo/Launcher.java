package hu.edzesnaplo;

/**
 * Külön belépési pont: így a program akkor is indul, ha a JavaFX
 * nincs modulként megadva (pl. IDE-ből vagy fat jar-ból futtatva).
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}
