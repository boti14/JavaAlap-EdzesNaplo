package hu.edzesnaplo.dao;

import hu.edzesnaplo.db.Database;
import hu.edzesnaplo.model.EdzesTetel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EdzesTetelDao {

    public List<EdzesTetel> findByEdzes(int edzesId) {
        List<EdzesTetel> lista = new ArrayList<>();
        String sql = "SELECT id, edzes_id, gyakorlat_id, sorozat, ismetles, suly FROM edzes_tetel WHERE edzes_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, edzesId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new EdzesTetel(
                            rs.getInt("id"),
                            rs.getInt("edzes_id"),
                            rs.getInt("gyakorlat_id"),
                            rs.getInt("sorozat"),
                            rs.getInt("ismetles"),
                            rs.getDouble("suly")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Edzéstételek lekérdezése sikertelen", e);
        }
        return lista;
    }

    public void insert(EdzesTetel t) {
        String sql = "INSERT INTO edzes_tetel (edzes_id, gyakorlat_id, sorozat, ismetles, suly) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, t.getEdzesId());
            ps.setInt(2, t.getGyakorlatId());
            ps.setInt(3, t.getSorozat());
            ps.setInt(4, t.getIsmetles());
            ps.setDouble(5, t.getSuly());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Edzéstétel mentése sikertelen", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM edzes_tetel WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Edzéstétel törlése sikertelen", e);
        }
    }
}
