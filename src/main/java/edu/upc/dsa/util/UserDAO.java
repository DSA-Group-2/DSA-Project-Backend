package edu.upc.dsa.util;

import edu.upc.dsa.domain.models.User;
import java.sql.*;
import java.util.HashMap;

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

    public static HashMap<String, Integer> inventario(String username) throws SQLException {
        String sql = "SELECT i.id_producto, i.cantidad FROM inventario i "
                + "JOIN jugadores j ON j.id = i.id_jugador WHERE j.username = ?";
        HashMap<String, Integer> res = new HashMap<>();

        try (Connection c = DBUtils.getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, username);
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) res.put(r.getString(1), r.getInt(2)); // una fila = un producto
            }
        }
        return res;
    }

    public static void guardarCompra(String username, double dinero, HashMap<String, Integer> items) throws SQLException {
        try (Connection c = DBUtils.getConnection()) {
            try (PreparedStatement s = c.prepareStatement("UPDATE productos SET ventas = ventas + ? WHERE id_producto = ?")) {
                for (java.util.Map.Entry<String, Integer> e : items.entrySet()) {
                    s.setInt(1, e.getValue());   // unidades compradas
                    s.setString(2, e.getKey());  // producto
                    s.executeUpdate();
                }
            }
            c.setAutoCommit(false);
            try {
                try (PreparedStatement s = c.prepareStatement("UPDATE jugadores SET dinero = ? WHERE username = ?")) {
                    s.setDouble(1, dinero);
                    s.setString(2, username);
                    s.executeUpdate();
                }
                String sql = "INSERT INTO inventario (id_jugador, id_producto, cantidad) "
                        + "SELECT id, ?, ? FROM jugadores WHERE username = ? "
                        + "ON DUPLICATE KEY UPDATE cantidad = cantidad + VALUES(cantidad)";
                try (PreparedStatement s = c.prepareStatement(sql)) {
                    for (java.util.Map.Entry<String, Integer> e : items.entrySet()) {
                        s.setString(1, e.getKey());
                        s.setInt(2, e.getValue());
                        s.setString(3, username);
                        s.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();                          
                throw e;
            }
        }
    }
    public static HashMap<String, User> todos() throws SQLException {
        HashMap<String, User> res = new HashMap<>();
        try (Connection c = DBUtils.getConnection();
             PreparedStatement s = c.prepareStatement("SELECT username FROM jugadores ORDER BY username"); // solo el nombre
             ResultSet r = s.executeQuery()) {
            while (r.next()) {                                   // una fila por jugador
                String u = r.getString("username");
                res.put(u, new User(u, null, null, 0));          // sin email ni contraseña
            }
        }
        return res;
    }

    // necesaria para insertar y solo insertar un producto, literal un trozo del codigo de guardar compra
    public static void addRemoveItem(String username, String item, int cantidad) throws SQLException {
        try (Connection c = DBUtils.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (cantidad == 1) {
                    String sql = "INSERT INTO inventario (id_jugador, id_producto, cantidad) "
                            + "SELECT id, ?, 1 FROM jugadores WHERE username = ? "
                            + "ON DUPLICATE KEY UPDATE cantidad = cantidad + VALUES(cantidad)";
                    try (PreparedStatement s = c.prepareStatement(sql)) {
                        s.setString(1, item);
                        s.setString(2, username);
                        s.executeUpdate();
                    }
                    c.commit();
                } else if (cantidad == -1) {
                    String sql = "UPDATE inventario SET cantidad = cantidad - 1 "
                            + "WHERE id_producto = ? "
                            + "AND id_jugador = (SELECT id FROM jugadores WHERE username = ?) "
                            + "AND cantidad > 0";
                    try (PreparedStatement s = c.prepareStatement(sql)) {
                        s.setString(1, item);
                        s.setString(2, username);
                        s.executeUpdate();
                    }
                    c.commit();
                }

            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}