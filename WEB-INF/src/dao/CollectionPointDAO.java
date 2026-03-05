package dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ds.DS;
import dto.CollectionPoint;

public class CollectionPointDAO {

    public CollectionPoint findById(int id) {
        String query = "SELECT * FROM CollectionPoint WHERE id = ?";
        try {
            Connection con = new DS().getConnection();
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String nom = rs.getString("adresse");
                int capacite = rs.getInt("capacitemax");
                return new CollectionPoint(id, nom, capacite);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public void create(CollectionPoint collectionPoint) {
        if(findById(collectionPoint.getId())==null) return;

        try {
            Connection con = new DS().getConnection();
            String statement = "INSERT INTO WasteType VALUES (?, ?,?);";
            PreparedStatement ps = con.prepareStatement(statement);

            ps.setInt(1, collectionPoint.getId());
            ps.setString(2, collectionPoint.getAddresse());
            ps.setInt(3, collectionPoint.getCapaciteMax());
            ps.executeQuery();
        } catch (Exception e) {
            System.out.println("Erreur lors de l'insertion du nouveau point de collection:\n"+collectionPoint);
        }
    }
}
