package hu.edzesnaplo.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Az SQLite adatbázis kezelése. A fájl a felhasználó home könyvtárában
 * jön létre: ~/.edzesnaplo/edzesnaplo.db
 */
public final class Database {

    private static final Path DB_DIR = Path.of(System.getProperty("user.home"), ".edzesnaplo");
    private static final Path DB_FILE = DB_DIR.resolve("edzesnaplo.db");
    private static final String URL = "jdbc:sqlite:" + DB_FILE;

    private Database() {
    }

    /** Minden műveletnél új kapcsolat; try-with-resources-szal zárd le. */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    /** Létrehozza a könyvtárat és a táblákat, ha még nem léteznek. */
    public static void init() {
        try {
            Files.createDirectories(DB_DIR);
        } catch (IOException e) {
            throw new RuntimeException("Nem sikerült létrehozni az adatkönyvtárat: " + DB_DIR, e);
        }

        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS gyakorlat (
                        id          INTEGER PRIMARY KEY AUTOINCREMENT,
                        nev         TEXT NOT NULL,
                        izomcsoport TEXT
                    )""");
            st.execute("""
                    CREATE TABLE IF NOT EXISTS edzes (
                        id            INTEGER PRIMARY KEY AUTOINCREMENT,
                        datum         TEXT NOT NULL,
                        idotartam_perc INTEGER NOT NULL DEFAULT 0,
                        megjegyzes    TEXT
                    )""");
            st.execute("""
                    CREATE TABLE IF NOT EXISTS edzes_tetel (
                        id           INTEGER PRIMARY KEY AUTOINCREMENT,
                        edzes_id     INTEGER NOT NULL REFERENCES edzes(id) ON DELETE CASCADE,
                        gyakorlat_id INTEGER NOT NULL REFERENCES gyakorlat(id),
                        sorozat      INTEGER NOT NULL,
                        ismetles     INTEGER NOT NULL,
                        suly         REAL NOT NULL
                    )""");
        } catch (SQLException e) {
            throw new RuntimeException("Adatbázis inicializálási hiba", e);
        }
    }

    public static Path getDbFile() {
        return DB_FILE;
    }
}
