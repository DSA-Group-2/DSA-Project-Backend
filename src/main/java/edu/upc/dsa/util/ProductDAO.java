package edu.upc.dsa.util;

import edu.upc.dsa.domain.models.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public static int contar() throws SQLException {
        try (Connection c = DBUtils.getConnection();
             PreparedStatement s = c.prepareStatement("SELECT COUNT(*) FROM productos");
             ResultSet r = s.executeQuery()) {
            r.next();
            return r.getInt(1);
        }
    }

    public static List<Product> todos() throws SQLException {
        List<Product> res = new ArrayList<>();
        try (Connection c = DBUtils.getConnection();
             PreparedStatement s = c.prepareStatement("SELECT id_producto, nombre, precio, imagen, ventas FROM productos");
             ResultSet r = s.executeQuery()) {
            while (r.next()) {
                Product p = new Product(r.getString(1), r.getString(2), r.getDouble(3), r.getString(4));
                p.setSales(r.getInt(5));
                res.add(p);
            }
        }
        return res;
    }

    public static void insert(String id, String nombre, double precio, String imagen) throws SQLException {
        try (Connection c = DBUtils.getConnection();
             PreparedStatement s = c.prepareStatement("INSERT INTO productos (id_producto, nombre, precio, imagen) VALUES (?, ?, ?, ?)")) {
            s.setString(1, id); s.setString(2, nombre); s.setDouble(3, precio); s.setString(4, imagen);
            s.executeUpdate();
        }
    }

    public static void update(Product p) throws SQLException {
        try (Connection c = DBUtils.getConnection();
             PreparedStatement s = c.prepareStatement("UPDATE productos SET nombre = ?, precio = ?, imagen = ? WHERE id_producto = ?")) {
            s.setString(1, p.getName()); s.setDouble(2, p.getPrice());
            s.setString(3, p.getImage_url()); s.setString(4, p.getId());
            s.executeUpdate();
        }
    }

    public static void delete(String id) throws SQLException {
        try (Connection c = DBUtils.getConnection();
             PreparedStatement s = c.prepareStatement("DELETE FROM productos WHERE id_producto = ?")) {
            s.setString(1, id);
            s.executeUpdate();
        }
    }
}