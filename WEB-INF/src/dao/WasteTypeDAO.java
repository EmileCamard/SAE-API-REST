package dao;

import ds.DS;
import dto.WasteType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class WasteTypeDAO {

    public WasteType findById(int id) {

        String query = "SELECT * FROM WasteType WHERE id = ?";

        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new WasteType(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getInt("pointsPerKilo")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }


    public ArrayList<WasteType> findAll() {

        ArrayList<WasteType> list = new ArrayList<>();
        String query = "SELECT * FROM WasteType";

        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                WasteType wt = new WasteType(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getInt("pointsPerKilo")
                );

                list.add(wt);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }


    public void create(WasteType wasteType) {

        String query = "INSERT INTO WasteType(nom, pointsPerKilo) VALUES (?, ?)";

        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, wasteType.getNom());
            ps.setInt(2, wasteType.getPointsPerKilo());

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public int update(WasteType wasteType) {

        String query = "UPDATE WasteType SET nom = ?, pointsPerKilo = ? WHERE id = ?";

        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, wasteType.getNom());
            ps.setInt(2, wasteType.getPointsPerKilo());
            ps.setInt(3, wasteType.getId());

            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }


    public int delete(int id) {

        String query = "DELETE FROM WasteType WHERE id = ?";

        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, id);

            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

}