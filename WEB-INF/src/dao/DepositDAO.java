package dao;

import ds.DS;
import dto.Deposit;

import java.sql.*;
import java.util.ArrayList;

public class DepositDAO {

    public ArrayList<Deposit> findAll() {
        ArrayList<Deposit> list = new ArrayList<>();
        String query = """
                SELECT d.*, w.nom as wasteTypeName, cp.adresse as pointAddress
                FROM Deposit d
                JOIN WasteType w ON d.wasteTypeId = w.id
                JOIN CollectionPoint cp ON d.pointId = cp.id
                """;

        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Deposit d = new Deposit(
                        rs.getInt("id"),
                        rs.getInt("userId"),
                        rs.getInt("pointId"),
                        rs.getInt("wasteTypeId"),
                        rs.getDouble("poids"),
                        rs.getTimestamp("dateDepot"),
                        rs.getBoolean("collecte"),
                        rs.getString("wasteTypeName"),
                        rs.getString("pointAddress")
                );
                list.add(d);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public Deposit findById(int id) {
        String query = """
                SELECT d.*, w.nom as wasteTypeName, cp.adresse as pointAddress
                FROM Deposit d
                JOIN WasteType w ON d.wasteTypeId = w.id
                JOIN CollectionPoint cp ON d.pointId = cp.id
                WHERE d.id = ?
                """;
        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Deposit(
                        rs.getInt("id"),
                        rs.getInt("userId"),
                        rs.getInt("pointId"),
                        rs.getInt("wasteTypeId"),
                        rs.getDouble("poids"),
                        rs.getTimestamp("dateDepot"),
                        rs.getBoolean("collecte"),
                        rs.getString("wasteTypeName"),
                        rs.getString("pointAddress")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public int create(Deposit d) throws SQLException {
        if (d.getPoids() <= 0) {
            throw new IllegalArgumentException("Le poids doit être positif.");
        }

        String query = "INSERT INTO Deposit(userId, pointId, wasteTypeId, poids, dateDepot, collecte) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, d.getUserId());
            ps.setInt(2, d.getPointId());
            ps.setInt(3, d.getWasteTypeId());
            ps.setDouble(4, d.getPoids());
            ps.setTimestamp(5, d.getDateDepot() != null ? new Timestamp(d.getDateDepot().getTime()) : new Timestamp(System.currentTimeMillis()));
            ps.setBoolean(6, d.isCollecte());

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("La création du dépôt a échoué, aucune ligne affectée.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    d.setId(keys.getInt(1));
                }
            }

            return d.getId();

        }
    }

    public void createBatch(java.util.List<Deposit> deposits) throws SQLException {
        String query = "INSERT INTO Deposit(userId, pointId, wasteTypeId, poids, dateDepot, collecte) VALUES (?, ?, ?, ?, ?, ?)";

        Connection con = new DS().getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            con.setAutoCommit(false); 

            for (Deposit d : deposits) {
                if (d.getPoids() <= 0) {
                    System.err.println("Skipping deposit with invalid weight: " + d.getPoids());
                    continue;
                }
                ps.setInt(1, d.getUserId());
                ps.setInt(2, d.getPointId());
                ps.setInt(3, d.getWasteTypeId());
                ps.setDouble(4, d.getPoids());
                ps.setTimestamp(5, d.getDateDepot() != null ? new Timestamp(d.getDateDepot().getTime()) : new Timestamp(System.currentTimeMillis()));
                ps.setBoolean(6, d.isCollecte());
                ps.addBatch();
            }

            ps.executeBatch();
            con.commit(); 
        } catch (SQLException e) {
            con.rollback(); 
            throw e; 
        } finally {
            con.close();
        }
    }

    public int update(Deposit d) {
        String query = "UPDATE Deposit SET poids = ?, collecte = ? WHERE id = ?";
        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setDouble(1, d.getPoids());
            ps.setBoolean(2, d.isCollecte());
            ps.setInt(3, d.getId());

            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double getUncollectedWeightForPoint(int pointId) {
        String query = "SELECT SUM(poids) FROM Deposit WHERE pointId = ? AND collecte = false";
        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, pointId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
}
