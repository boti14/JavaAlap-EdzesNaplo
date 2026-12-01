import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdatbazisKezelo {
    private static final String URL = "jdbc:sqlite:edzesnaplo.db";

    public AdatbazisKezelo() {
        tablaLetrehozasaHaKell();
    }

    private void tablaLetrehozasaHaKell() {
        String sql = """
                CREATE TABLE IF NOT EXISTS edzesek (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    datum TEXT NOT NULL,
                    heti_napok INTEGER NOT NULL,
                    felosztas TEXT,
                    gyakorlat TEXT NOT NULL,
                    szett TEXT,
                    ismetles TEXT,
                    cardio_lepesek INTEGER NOT NULL
                );
                """;

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Hiba a tábla létrehozásakor: " + e.getMessage());
        }
    }

    public void edzesMentese(EdzesAdat edzes) {
        String sql = """
                INSERT INTO edzesek (datum, heti_napok, felosztas, gyakorlat, szett, ismetles, cardio_lepesek)
                VALUES (?, ?, ?, ?, ?, ?, ?);
                """;

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, edzes.getDatum().toString());
            pstmt.setInt(2, edzes.getHetiNapokSzama());
            pstmt.setString(3, edzes.getEdzesFelosztas());
            pstmt.setString(4, edzes.getGyakorlat());
            pstmt.setString(5, edzes.getSzett());
            pstmt.setString(6, edzes.getIsmetlesSzam());
            pstmt.setInt(7, edzes.getCardioLepesek());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Hiba a mentéskor: " + e.getMessage());
        }
    }

    public List<EdzesAdat> osszesEdzesBetoltese() {
        return edzesekSzurese("", "");
    }

    public List<EdzesAdat> edzesekSzurese(String gyakorlatKereso, String datumKereso) {
        List<EdzesAdat> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id, datum, heti_napok, felosztas, gyakorlat, szett, ismetles, cardio_lepesek FROM edzesek WHERE 1=1"
        );
        List<String> parameterek = new ArrayList<>();

        String gyTisztitott = (gyakorlatKereso == null) ? "" : gyakorlatKereso.trim();
        String dTisztitott = (datumKereso == null) ? "" : datumKereso.trim();

        if (!gyTisztitott.isEmpty()) {
            sql.append(" AND LOWER(gyakorlat) LIKE LOWER(?)");
            parameterek.add("%" + gyTisztitott + "%");
        }

        if (!dTisztitott.isEmpty()) {
            sql.append(" AND datum = ?");
            parameterek.add(dTisztitott);
        }

        sql.append(" ORDER BY id ASC;");

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameterek.size(); i++) {
                pstmt.setString(i + 1, parameterek.get(i));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    EdzesAdat adat = new EdzesAdat(
                            rs.getInt("id"),
                            rs.getString("datum"),
                            rs.getInt("heti_napok"),
                            rs.getString("felosztas"),
                            rs.getString("gyakorlat"),
                            rs.getString("szett"),
                            rs.getString("ismetles"),
                            rs.getInt("cardio_lepesek")
                    );
                    lista.add(adat);
                }
            }
        } catch (SQLException e) {
            System.out.println("Hiba a szűréskor: " + e.getMessage());
        }
        return lista;
    }

    public boolean edzesTorleseIdAlapjan(int id) {
        String sql = "DELETE FROM edzesek WHERE id = ?;";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int toroltSorok = pstmt.executeUpdate();
            return toroltSorok > 0;
        } catch (SQLException e) {
            System.out.println("Hiba a törléskor: " + e.getMessage());
            return false;
        }
    }
}