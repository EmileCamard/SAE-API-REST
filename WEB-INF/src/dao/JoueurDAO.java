package dao;

import ds.DS;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JoueurDAO {
    public JoueurDAO() {}

    public Class findById(int id) {
        String query = "SELECT * FROM joueur WHERE jno = ?";
        try {
            Connection con = new DS().getConnection();
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String pseudo = rs.getString("pseudo");
                String email = rs.getString("email");
                String pwd = rs.getString("pwd");
                int elo = rs.getInt("elo");
                return new Joueur(id, pseudo, email, pwd, elo);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public void create(Joueur joueur) {
        if(findById(joueur.getId())==null) return;

        try {
            Connection con = new DS().getConnection();
            String statement = "INSERT INTO joueur VALUES (?, ?, ?, ?, ?);";
            PreparedStatement ps = con.prepareStatement(statement);

            ps.setInt(1, joueur.getId());
            ps.setString(2, joueur.getPseudo());
            ps.setString(3, joueur.getEmail());
            ps.setString(4, joueur.getPwd());
            ps.setInt(5, joueur.getElo());
            ps.executeQuery();
        } catch (Exception e) {
            System.out.println("Erreur lors de l'insertion du nouveau joueur:\n"+joueur);
        }
    }
}
