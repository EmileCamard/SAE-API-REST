package dao;

import ds.DS;
import dto.WasteType;

import java.sql.*;
import java.util.ArrayList;

public class WasteTypeDAO {

    public ArrayList<WasteType> findAll() {
        ArrayList<WasteType> list = new ArrayList<>();
        String query = "SELECT * FROM WasteType ORDER BY id";
        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new WasteType(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getInt("pointsPerKilo")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public WasteType findById(int id) {
        String query = "SELECT * FROM WasteType WHERE id = ?";
        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new WasteType(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getInt("pointsPerKilo")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int create(WasteType wt) throws SQLException {
        String query = "INSERT INTO WasteType(nom, pointsPerKilo) VALUES (?, ?) RETURNING id";
        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, wt.getNom());
            ps.setInt(2, wt.getPointsPerKilo());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    wt.setId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public int update(WasteType wt) throws SQLException {
        String query = "UPDATE WasteType SET nom = ?, pointsPerKilo = ? WHERE id = ?";
        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, wt.getNom());
            ps.setInt(2, wt.getPointsPerKilo());
            ps.setInt(3, wt.getId());
            return ps.executeUpdate();
        }
    }

    public int delete(int id) throws SQLException {
        if (isWasteTypeInUse(id)) {
            throw new SQLException("Waste type is in use and cannot be deleted.", "23000");
        }
        String query = "DELETE FROM WasteType WHERE id = ?";
        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    private boolean isWasteTypeInUse(int wasteTypeId) throws SQLException {
        String query = "SELECT 1 FROM Deposit WHERE wasteTypeId = ? LIMIT 1";
        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, wasteTypeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
