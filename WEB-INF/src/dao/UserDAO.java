package dao;

import ds.DS;
import dto.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User findById(int id) {
        String query = "SELECT * FROM Users WHERE id = ?";
        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("login"), rs.getString("password"), rs.getString("role"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public User findByCredentials(String login, String password) {
        String query = "SELECT * FROM Users WHERE login = ? AND password = ?";
        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, login);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("id"), rs.getString("login"), rs.getString("password"), rs.getString("role"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<User> leaderboard() {
        List<User> list = new ArrayList<>();
        String query = """
                SELECT u.id, u.login, u.role, SUM(d.poids * w.pointsPerKilo) as score
                FROM Users u
                JOIN Deposit d ON u.id = d.userId
                JOIN WasteType w ON d.wasteTypeId = w.id
                GROUP BY u.id, u.login, u.role
                ORDER BY score DESC
                LIMIT 10
                """;
        try (Connection con = new DS().getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new User(rs.getInt("id"), rs.getString("login"), rs.getString("role"), rs.getDouble("score")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
