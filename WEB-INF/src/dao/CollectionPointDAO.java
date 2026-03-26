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
                        rs.getInt("capaciteMax"));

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
                           wt.id as wt_id, wt.nom as wt_nom, wt.pointsPerKilo as wt_pk
                    FROM CollectionPoint cp
                    LEFT JOIN accepts a ON cp.id = a.pointid
                    LEFT JOIN WasteType wt ON a.wastetypeid = wt.id
                    WHERE cp.id = ?
                """;

        CollectionPoint cp = null;

        try (Connection con = new DS().getConnection();
                PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (cp == null) {
                        cp = new CollectionPoint(
                                rs.getInt("id"),
                                rs.getString("adresse"),
                                rs.getInt("capaciteMax"));
                    }
                    int wasteTypeId = rs.getInt("wt_id");
                    if (!rs.wasNull()) {
                        WasteType wt = new WasteType(wasteTypeId, rs.getString("wt_nom"), rs.getInt("wt_pk"));
                        if (cp.getAcceptedWasteTypes().stream().noneMatch(w -> w.getId() == wt.getId())) {
                            cp.addWasteType(wt);
                        }
                    }
                }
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

            ps.setString(1, cp.getAdresse());
            ps.setInt(2, cp.getCapaciteMax());
            ps.setInt(3, cp.getId());

            return ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int clearDeposits(int pointId) {
        String query = "UPDATE Deposit SET collecte = true WHERE pointId = ?";
        try (Connection con = new DS().getConnection();
                PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, pointId);
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public ArrayList<CollectionPoint> findOverloaded() {
        ArrayList<CollectionPoint> list = new ArrayList<>();
        String query = """
                SELECT cp.id, cp.adresse, cp.capaciteMax, COALESCE(SUM(d.poids), 0) as currentWeight
                FROM CollectionPoint cp
                LEFT JOIN Deposit d ON cp.id = d.pointId AND d.collecte = false
                GROUP BY cp.id, cp.adresse, cp.capaciteMax
                HAVING COALESCE(SUM(d.poids), 0) > cp.capaciteMax * 0.8
                """;

        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new CollectionPoint(
                        rs.getInt("id"),
                        rs.getString("adresse"),
                        rs.getInt("capaciteMax")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
