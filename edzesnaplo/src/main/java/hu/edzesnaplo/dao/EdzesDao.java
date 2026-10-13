package hu.edzesnaplo.dao;

import hu.edzesnaplo.db.Database;
import hu.edzesnaplo.model.Edzes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EdzesDao {

    public List<Edzes> findAll() {
        List<Edzes> lista = new ArrayList<>();
        String sql = "SELECT id, datum, idotartam_perc, megjegyzes FROM edzes ORDER BY datum DESC, id DESC";
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Edzes(
                        rs.getInt("id"),
                        LocalDate.parse(rs.getString("datum")),
                        rs.getInt("idotartam_perc"),
                        rs.getString("megjegyzes")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Edzések lekérdezése sikertelen", e);
        }
        return lista;
    }

    public void insert(Edzes e) {
        String sql = "INSERT INTO edzes (datum, idotartam_perc, megjegyzes) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getDatum().toString());
            ps.setInt(2, e.getIdotartamPerc());
            ps.setString(3, e.getMegjegyzes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    e.setId(keys.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Edzés mentése sikertelen", ex);
        }
    }

    public void update(Edzes e) {
        String sql = "UPDATE edzes SET datum = ?, idotartam_perc = ?, megjegyzes = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getDatum().toString());
            ps.setInt(2, e.getIdotartamPerc());
            ps.setString(3, e.getMegjegyzes());
            ps.setInt(4, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Edzés módosítása sikertelen", ex);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM edzes WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Edzés törlése sikertelen", e);
        }
    }
}
