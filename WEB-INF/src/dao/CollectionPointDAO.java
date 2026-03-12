package dao;

import ds.DS;
import dto.CollectionPoint;
import dto.WasteType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;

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

    public HashMap<CollectionPoint, ArrayList<WasteType>> findById(int id) {
        HashMap<CollectionPoint, ArrayList<WasteType>> res = new HashMap<>();
        String query = """
                    SELECT cp.id, cp.adresse, cp.capaciteMax, a.wastetypeid
                    FROM CollectionPoint cp
                    LEFT JOIN accepts a ON cp.id = a.pointid
                    WHERE cp.id = ?
                """;

        CollectionPoint cp = null;
        WasteTypeDAO WTD = new WasteTypeDAO();
        ArrayList<WasteType> aw = new ArrayList<>();

        try (Connection con = new DS().getConnection();
                PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                if (cp == null) {
                    cp = new CollectionPoint(
                            rs.getInt("id"),
                            rs.getString("adresse"),
                            rs.getInt("capaciteMax"));
                }
                int wasteTypeId = rs.getInt("wastetypeid");
                if (!rs.wasNull()) {
                    WasteType wt = WTD.findById(wasteTypeId);
                    if (wt != null && !aw.contains(wt)) {
                        aw.add(wt);
                    }
                }
            }

            if (cp != null) {
                res.put(cp, aw);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return res;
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