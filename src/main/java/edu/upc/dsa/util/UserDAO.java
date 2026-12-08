package edu.upc.dsa.util;

import edu.upc.dsa.domain.models.User;
import java.sql.*;

public class UserDAO {
    public static void insert(User u) throws SQLException {
        String sql = "INSERT INTO jugadores (username, email, password) VALUES (?, ?, ?)";
        try (Connection c = DBUtils.getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, u.getUsername());
            s.setString(2, u.getEmail());
            s.setString(3, u.getPassword());
            s.executeUpdate();
        }
    }


    public static User find(String username, String password) throws SQLException {
        String sql = "SELECT username, email, dinero FROM jugadores WHERE username = ?";
        if (password != null) sql += " AND password = ?";
        try (Connection c = DBUtils.getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, username);
            if (password != null) s.setString(2, password);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next()) return null;
                return new User(r.getString("username"), r.getString("email"), null, r.getDouble("dinero"));
            }
        }
    }
}