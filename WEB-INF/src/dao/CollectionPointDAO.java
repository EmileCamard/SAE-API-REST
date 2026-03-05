package dao;
import java.lang.reflect.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import ds.DS;
import dto.CollectionPoint;
import dto.WasteType;

public class CollectionPointDAO {

    public Map<CollectionPoint, ArrayList> findById(int id) {
        Connection con= null;
        String query = "SELECT * FROM CollectionPoint JOIN accepts ON CollectionPoint.id = accepts.pointid WHERE id = ?";
        try {
            con = new DS().getConnection();
            Map<CollectionPoint, ArrayList> FullInfo = new HashMap<>();
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            ArrayList<WasteType> Allingr = new ArrayList<>();
            WasteTypeDAO WTD = new WasteTypeDAO();
            CollectionPoint C = null;
            if (rs.next()) {
                String nom = rs.getString("adresse");
                int capacite = rs.getInt("capacitemax");
                C = new CollectionPoint(id, nom, capacite);
                Allingr.add(WTD.findById(rs.getInt("wastetypeid")));
            }
            
            FullInfo.put(C, Allingr);
            return FullInfo;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        finally{
            try{
                con.close();
            } catch (SQLException e ){
                            throw new RuntimeException(e);
            }
        }
    }

    public void create(CollectionPoint collectionPoint) {
        if(findById(collectionPoint.getId())==null) return;
        Connection con = null;
        try {
            con = new DS().getConnection();
            String statement = "INSERT INTO WasteType VALUES (?, ?,?);";
            PreparedStatement ps = con.prepareStatement(statement);

            ps.setInt(1, collectionPoint.getId());
            ps.setString(2, collectionPoint.getAddresse());
            ps.setInt(3, collectionPoint.getCapaciteMax());
            ps.executeQuery();
        } catch (Exception e) {
            System.out.println("Erreur lors de l'insertion du nouveau point de collection:\n"+collectionPoint);
        }
                finally{
            try{
                con.close();
            } catch (SQLException e ){
                            throw new RuntimeException(e);
            }
        }
    }

         public ArrayList<CollectionPoint> findAll() {
        CollectionPoint I = null;
            ArrayList<CollectionPoint> Allingr = new ArrayList<>();
            Connection con = null;
            try{
            con = new DS().getConnection();
            String query = "select * from CollectionPoint";
            PreparedStatement ps = con.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                int id = rs.getInt("id");
                String adresse = rs.getString("adresse");
                int capaciteMax = rs.getInt("capaciteMax");


                I = new CollectionPoint(id,adresse,capaciteMax);
                Allingr.add(I);
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        finally{
            try{
                con.close();
            } catch (SQLException e ){
                            throw new RuntimeException(e);
            }
        }
        return Allingr;
     }

         public int modif(CollectionPoint T) {
        String query = "UPDATE CollectionPoint SET adresse = ?, capaciteMax = ? where id = ?  ";
        Connection con = null;
        try {
            con = new DS().getConnection();
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, T.getId());
            ps.setString(2, T.getAddresse());
            ps.setInt(3, T.getCapaciteMax());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        finally{
            try{
                con.close();
            } catch (SQLException e ){
                            throw new RuntimeException(e);
            }
        }
    }
}
