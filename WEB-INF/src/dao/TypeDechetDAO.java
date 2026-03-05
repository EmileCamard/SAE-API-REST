    package dao;

import ds.DS;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import dto.TypeDechet;

public class TypeDechetDAO {

    public TypeDechet findById(int id) {
        String query = "SELECT * FROM WasteType WHERE id = ?";
        try {
            Connection con = new DS().getConnection();
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String nom = rs.getString("nom");
                int pointsPerKilo = rs.getInt("pointsPerKilo");
                return new TypeDechet(id, nom, pointsPerKilo);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public void create(TypeDechet D) {
        if(findById(D.getId())==null) return;

        try {
            Connection con = new DS().getConnection();
            String statement = "INSERT INTO WasteType VALUES (?, ?,?);";
            PreparedStatement ps = con.prepareStatement(statement);

            ps.setInt(1, D.getId());
            ps.setString(2, D.getNom());
            ps.setInt(3, D.getPointsPerKilo());
            ps.executeQuery();
        } catch (Exception e) {
            System.out.println("Erreur lors de l'insertion du nouveau joueur:\n"+D);
        }
    }
}
