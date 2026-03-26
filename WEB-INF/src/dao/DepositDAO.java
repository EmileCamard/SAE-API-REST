package dao;

import ds.DS;
import dto.Deposit;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class DepositDAO {

    public ArrayList<Deposit> findAll() {
        ArrayList<Deposit> list = new ArrayList<>();
        String query = "SELECT * FROM Deposit";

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
                        rs.getTimestamp("dateDepot").toLocalDateTime(),
                        rs.getBoolean("collecte")
                );
                list.add(d);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public Deposit findById(int id) {
        String query = "SELECT * FROM Deposit WHERE id = ?";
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
                        rs.getTimestamp("dateDepot").toLocalDateTime(),
                        rs.getBoolean("collecte")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public int create(Deposit d) throws Exception {
        if (d.getPoids() <= 0) throw new Exception("Poids invalide");

        String query = "INSERT INTO Deposit(userId, pointId, wasteTypeId, poids, dateDepot, collecte) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, d.getUserId());
            ps.setInt(2, d.getPointId());
            ps.setInt(3, d.getWasteTypeId());
            ps.setDouble(4, d.getPoids());
            ps.setTimestamp(5, Timestamp.valueOf(d.getDateDepot()));
            ps.setBoolean(6, d.isCollecte());

            int rows = ps.executeUpdate();
            if (rows == 0) throw new Exception("Erreur création dépôt");

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) d.setId(keys.getInt(1));

            return d.getId();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new Exception("Erreur SQL");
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
}