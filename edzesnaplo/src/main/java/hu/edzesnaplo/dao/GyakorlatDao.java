package hu.edzesnaplo.dao;

import hu.edzesnaplo.db.Database;
import hu.edzesnaplo.model.Gyakorlat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class GyakorlatDao {

    public List<Gyakorlat> findAll() {
        List<Gyakorlat> lista = new ArrayList<>();
        String sql = "SELECT id, nev, izomcsoport FROM gyakorlat ORDER BY nev";
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Gyakorlat(rs.getInt("id"), rs.getString("nev"), rs.getString("izomcsoport")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gyakorlatok lekérdezése sikertelen", e);
        }
        return lista;
    }

    public void insert(Gyakorlat g) {
        String sql = "INSERT INTO gyakorlat (nev, izomcsoport) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, g.getNev());
            ps.setString(2, g.getIzomcsoport());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    g.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gyakorlat mentése sikertelen", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM gyakorlat WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gyakorlat törlése sikertelen (használatban lehet)", e);
        }
    }
}
