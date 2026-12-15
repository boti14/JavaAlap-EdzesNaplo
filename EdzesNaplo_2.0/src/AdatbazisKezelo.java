import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class AdatbazisKezelo {
    private static final String URL = "jdbc:sqlite:data/edzesnaplo_v2.db";

    public AdatbazisKezelo() {
        tablaLetrehozasaHaKell();
    }

    private Connection kapcsolodj() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    private void tablaLetrehozasaHaKell() {
        String alkalmakSql = """
                CREATE TABLE IF NOT EXISTS edzes_alkalmak (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    datum TEXT NOT NULL,
                    felosztas TEXT
                );
                """;

        String gyakorlatokSql = """
                CREATE TABLE IF NOT EXISTS edzes_gyakorlatok (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    alkalom_id INTEGER NOT NULL,
                    gyakorlat_nev TEXT NOT NULL,
                    suly_kg REAL NOT NULL,
                    ismetles INTEGER NOT NULL,
                    FOREIGN KEY (alkalom_id) REFERENCES edzes_alkalmak(id) ON DELETE CASCADE
                );
                """;

        try (Connection conn = kapcsolodj();
             Statement stmt = conn.createStatement()) {
            stmt.execute(alkalmakSql);
            stmt.execute(gyakorlatokSql);
        } catch (SQLException e) {
            System.out.println("Hiba a táblák létrehozásakor: " + e.getMessage());
        }
    }

    // Új alkalom és a hozzá tartozó gyakorlatok mentése tranzakcióban
    public boolean alkalomMentese(EdzesAlkalom alkalom) {
        String insertAlkalomSql = "INSERT INTO edzes_alkalmak (datum, felosztas) VALUES (?, ?);";
        String insertGyakorlatSql = """
                INSERT INTO edzes_gyakorlatok (alkalom_id, gyakorlat_nev, suly_kg, ismetles)
                VALUES (?, ?, ?, ?);
                """;

        try (Connection conn = kapcsolodj()) {
            conn.setAutoCommit(false);
            try {
                int ujAlkalomId;
                try (PreparedStatement pstmt = conn.prepareStatement(insertAlkalomSql, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, alkalom.getDatum().toString());
                    pstmt.setString(2, alkalom.getFelosztas());
                    pstmt.executeUpdate();

                    try (ResultSet keys = pstmt.getGeneratedKeys()) {
                        if (!keys.next()) {
                            conn.rollback();
                            return false;
                        }
                        ujAlkalomId = keys.getInt(1);
                    }
                }

                try (PreparedStatement gyStmt = conn.prepareStatement(insertGyakorlatSql)) {
                    for (GyakorlatTetel gy : alkalom.getGyakorlatok()) {
                        gyStmt.setInt(1, ujAlkalomId);
                        gyStmt.setString(2, gy.getGyakorlatNev());
                        gyStmt.setDouble(3, gy.getSulyKg());
                        gyStmt.setInt(4, gy.getIsmetles());
                        gyStmt.addBatch();
                    }
                    gyStmt.executeBatch();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Hiba az alkalom mentésekor (rollback): " + e.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Kapcsolódási hiba mentéskor: " + e.getMessage());
            return false;
        }
    }

    // Alkalom adatainak (dátum, felosztás) módosítása
    public boolean alkalomModositasa(int alkalomId, String datumStr, String felosztas) {
        String sql = "UPDATE edzes_alkalmak SET datum = ?, felosztas = ? WHERE id = ?;";
        LocalDate feldolgozottDatum = EdzesAlkalom.datumFeldolgozas(datumStr);

        try (Connection conn = kapcsolodj();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, feldolgozottDatum.toString());
            pstmt.setString(2, felosztas == null ? "" : felosztas.trim());
            pstmt.setInt(3, alkalomId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Hiba az alkalom módosításakor: " + e.getMessage());
            return false;
        }
    }

    // Teljes alkalom törlése (a kapcsolt gyakorlatok CASCADE-del törlődnek)
    public boolean alkalomTorlese(int alkalomId) {
        String sql = "DELETE FROM edzes_alkalmak WHERE id = ?;";

        try (Connection conn = kapcsolodj();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, alkalomId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Hiba az alkalom törlésekor: " + e.getMessage());
            return false;
        }
    }

    // Új gyakorlat hozzáadása egy már meglévő alkalomhoz
    public boolean gyakorlatHozzaadasaAlkalomhoz(int alkalomId, GyakorlatTetel gyakorlat) {
        String sql = """
                INSERT INTO edzes_gyakorlatok (alkalom_id, gyakorlat_nev, suly_kg, ismetles)
                VALUES (?, ?, ?, ?);
                """;

        try (Connection conn = kapcsolodj();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, alkalomId);
            pstmt.setString(2, gyakorlat.getGyakorlatNev());
            pstmt.setDouble(3, gyakorlat.getSulyKg());
            pstmt.setInt(4, gyakorlat.getIsmetles());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Hiba a gyakorlat hozzáadásakor: " + e.getMessage());
            return false;
        }
    }

    // Egy adott gyakorlatsor módosítása
    public boolean gyakorlatModositasa(GyakorlatTetel gyakorlat) {
        String sql = """
                UPDATE edzes_gyakorlatok
                SET gyakorlat_nev = ?, suly_kg = ?, ismetles = ?
                WHERE id = ?;
                """;

        try (Connection conn = kapcsolodj();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, gyakorlat.getGyakorlatNev());
            pstmt.setDouble(2, gyakorlat.getSulyKg());
            pstmt.setInt(3, gyakorlat.getIsmetles());
            pstmt.setInt(4, gyakorlat.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Hiba a gyakorlat módosításakor: " + e.getMessage());
            return false;
        }
    }

    // Egy adott gyakorlatsor törlése
    public boolean gyakorlatTorlese(int gyakorlatId) {
        String sql = "DELETE FROM edzes_gyakorlatok WHERE id = ?;";

        try (Connection conn = kapcsolodj();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, gyakorlatId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Hiba a gyakorlat törlésekor: " + e.getMessage());
            return false;
        }
    }

    public List<EdzesAlkalom> osszesAlkalomBetoltese() {
        return alkalmakSzurese("", "");
    }

    // Szűrés gyakorlatnévre és/vagy dátumra; a találati alkalmakhoz a teljes gyakorlatsort betölti
    public List<EdzesAlkalom> alkalmakSzurese(String gyakorlatKereso, String datumKereso) {
        String gyTisztitott = (gyakorlatKereso == null) ? "" : gyakorlatKereso.trim();
        String dTisztitott = (datumKereso == null) ? "" : datumKereso.trim();

        String datumSzuro = null;
        if (!dTisztitott.isEmpty()) {
            datumSzuro = EdzesAlkalom.datumFeldolgozas(dTisztitott).toString();
        }

        StringBuilder alkalomSql = new StringBuilder(
                "SELECT DISTINCT a.id, a.datum, a.felosztas FROM edzes_alkalmak a " +
                        "LEFT JOIN edzes_gyakorlatok g ON g.alkalom_id = a.id WHERE 1=1"
        );
        List<String> parameterek = new ArrayList<>();

        if (!gyTisztitott.isEmpty()) {
            alkalomSql.append(" AND LOWER(g.gyakorlat_nev) LIKE LOWER(?)");
            parameterek.add("%" + gyTisztitott + "%");
        }
        if (datumSzuro != null) {
            alkalomSql.append(" AND a.datum = ?");
            parameterek.add(datumSzuro);
        }
        alkalomSql.append(" ORDER BY a.datum DESC, a.id DESC;");

        Map<Integer, AlkalomFejlec> talaltAlkalmak = new LinkedHashMap<>();

        try (Connection conn = kapcsolodj();
             PreparedStatement pstmt = conn.prepareStatement(alkalomSql.toString())) {

            for (int i = 0; i < parameterek.size(); i++) {
                pstmt.setString(i + 1, parameterek.get(i));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    talaltAlkalmak.put(id, new AlkalomFejlec(
                            id,
                            rs.getString("datum"),
                            rs.getString("felosztas")
                    ));
                }
            }

            if (talaltAlkalmak.isEmpty()) {
                return Collections.emptyList();
            }

            Map<Integer, List<GyakorlatTetel>> gyakorlatokAlkalmonkent = new HashMap<>();
            for (Integer id : talaltAlkalmak.keySet()) {
                gyakorlatokAlkalmonkent.put(id, new ArrayList<>());
            }

            String helykitoltok = String.join(",", Collections.nCopies(talaltAlkalmak.size(), "?"));
            String gySql = "SELECT id, alkalom_id, gyakorlat_nev, suly_kg, ismetles " +
                    "FROM edzes_gyakorlatok WHERE alkalom_id IN (" + helykitoltok + ") ORDER BY id ASC;";

            try (PreparedStatement gyStmt = conn.prepareStatement(gySql)) {
                int idx = 1;
                for (Integer id : talaltAlkalmak.keySet()) {
                    gyStmt.setInt(idx++, id);
                }
                try (ResultSet gyRs = gyStmt.executeQuery()) {
                    while (gyRs.next()) {
                        int alkalomId = gyRs.getInt("alkalom_id");
                        GyakorlatTetel tetel = new GyakorlatTetel(
                                gyRs.getInt("id"),
                                gyRs.getString("gyakorlat_nev"),
                                gyRs.getDouble("suly_kg"),
                                gyRs.getInt("ismetles")
                        );
                        gyakorlatokAlkalmonkent.get(alkalomId).add(tetel);
                    }
                }
            }

            List<EdzesAlkalom> eredmeny = new ArrayList<>();
            for (Map.Entry<Integer, AlkalomFejlec> entry : talaltAlkalmak.entrySet()) {
                AlkalomFejlec fejlec = entry.getValue();
                eredmeny.add(new EdzesAlkalom(
                        fejlec.id,
                        fejlec.datum,
                        fejlec.felosztas,
                        gyakorlatokAlkalmonkent.get(fejlec.id)
                ));
            }
            return eredmeny;

        } catch (SQLException e) {
            System.out.println("Hiba a lekérdezéskor: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    private record AlkalomFejlec(int id, String datum, String felosztas) {
    }
}