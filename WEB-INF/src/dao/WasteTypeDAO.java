    package dao;

import ds.DS;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dto.WasteType;

public class WasteTypeDAO {

    public WasteType findById(int id) {
        String query = "SELECT * FROM WasteType WHERE id = ?";
        try {
            Connection con = new DS().getConnection();
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String nom = rs.getString("nom");
                int pointsPerKilo = rs.getInt("pointsPerKilo");
                return new WasteType(id, nom, pointsPerKilo);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public void create(WasteType wasteType) {
        if(findById(wasteType.getId())==null) return;

        try {
            Connection con = new DS().getConnection();
            String statement = "INSERT INTO WasteType VALUES (?, ?,?);";
            PreparedStatement ps = con.prepareStatement(statement);

            ps.setInt(1, wasteType.getId());
            ps.setString(2, wasteType.getNom());
            ps.setInt(3, wasteType.getPointsPerKilo());
            ps.executeQuery();
        } catch (Exception e) {
            System.out.println("Erreur lors de l'insertion du nouveau joueur:\n"+wasteType);
        }
    }

    public int modif(WasteType wasteType) {
        String query = "UPDATE WasteType SET nom = ?, pointsPerKilo = ? where id = ?  ";
        try {
            Connection con = new DS().getConnection();
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, wasteType.getId());
            ps.setString(2, wasteType.getNom());
            ps.setInt(3, wasteType.getPointsPerKilo());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


     public ArrayList<WasteType> findAll() {
        WasteType I = null;
            ArrayList<WasteType> Allingr = new ArrayList<>();
        try{
            Connection con = new DS().getConnection();
            String query = "select * from WasteType";
            PreparedStatement ps = con.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                int id = rs.getInt("id");
                String nom = rs.getString("nom");
                int pointsPerKilo = rs.getInt("pointsPerKilo");


                I = new WasteType(id,nom,pointsPerKilo);
                Allingr.add(I);
            }
        } catch (Exception e) {
            System.out.println(e);
        }

        return Allingr;
     }

    public int Delete(int id) {
        String query = "DELETE * FROM WasteType WHERE id = ?";
        try {
            Connection con = new DS().getConnection();
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return 1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
