package dao;

import ds.DS;
import dto.CollectionPoint;
import dto.WasteType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class CollectionPointDAO {

    public ArrayList<CollectionPoint> findAll() {

        ArrayList<CollectionPoint> list = new ArrayList<>();
        String query = "SELECT * FROM CollectionPoint";

        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                CollectionPoint cp = new CollectionPoint(
                        rs.getInt("id"),
                        rs.getString("adresse"),
                        rs.getInt("capaciteMax")
                );

                list.add(cp);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }


    public CollectionPoint findById(int id) {

        String query = """
                SELECT cp.id, cp.adresse, cp.capaciteMax,
                       wt.id as wid, wt.nom, wt.pointsPerKilo
                FROM CollectionPoint cp
                LEFT JOIN accepts a ON cp.id = a.pointid
                LEFT JOIN WasteType wt ON a.wastetypeid = wt.id
                WHERE cp.id = ?
                """;

        CollectionPoint cp = null;

        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            ArrayList<WasteType> wasteTypes = new ArrayList<>();

            while (rs.next()) {

                if (cp == null) {
                    cp = new CollectionPoint(
                            rs.getInt("id"),
                            rs.getString("adresse"),
                            rs.getInt("capaciteMax")
                    );
                }

                int wid = rs.getInt("wid");

                if (wid != 0) {
                    WasteType wt = new WasteType(
                            wid,
                            rs.getString("nom"),
                            rs.getInt("pointsPerKilo")
                    );

                    wasteTypes.add(wt);
                }
            }

            if (cp != null) {
                cp.setWasteTypes(wasteTypes);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return cp;
    }


    public int update(CollectionPoint cp) {

        String query = "UPDATE CollectionPoint SET adresse = ?, capaciteMax = ? WHERE id = ?";

        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, cp.getAddresse());
            ps.setInt(2, cp.getCapaciteMax());
            ps.setInt(3, cp.getId());

            return ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }


    public int clearDeposits(int pointId) {

        String query = "DELETE FROM Deposit WHERE pointId = ?";

        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, pointId);

            return ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

}