package edu.upc.dsa.util;

import edu.upc.dsa.db.orm.FactorySession;
import edu.upc.dsa.db.orm.Session;
import edu.upc.dsa.db.orm.model.Productos;
import edu.upc.dsa.domain.models.Product;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ProductDAO {

    public static int contar() throws SQLException {
        Session session = null;
        try {
            session = FactorySession.openSession();
            return session.findAll(Productos.class).size();
        } catch (RuntimeException e) {
            throw new SQLException("Could not count products", e);
        } finally {
            if (session != null) session.close();
        }
    }

    public static List<Product> todos() throws SQLException {
        Session session = null;
        try {
            session = FactorySession.openSession();
            List<Product> products = new ArrayList<>();
            for (Productos row : session.findAll(Productos.class)) {
                Product product = new Product(row.getId_producto(), row.getNombre(), row.getPrecio(), row.getImagen());
                product.setSales(row.getVentas());
                products.add(product);
            }
            return products;
        } catch (RuntimeException e) {
            throw new SQLException("Could not list products", e);
        } finally {
            if (session != null) session.close();
        }
    }

    public static void insert(String id, String nombre, double precio, String imagen) throws SQLException {
        Session session = null;
        try {
            session = FactorySession.openSession();
            session.save(new Productos(id, nombre, precio, imagen, 0));
        } catch (RuntimeException e) {
            throw new SQLException("Could not insert product", e);
        } finally {
            if (session != null) session.close();
        }
    }

    public static void update(Product product) throws SQLException {
        Session session = null;
        try {
            session = FactorySession.openSession();
            HashMap<String, Object> params = new HashMap<>();
            params.put("id_producto", product.getId());
            List<Productos> matches = session.findAll(Productos.class, params);
            if (matches.isEmpty()) return;
            Productos row = matches.get(0);
            row.setNombre(product.getName());
            row.setPrecio(product.getPrice());
            row.setImagen(product.getImage_url());
            row.setVentas(product.getSales());
            session.update(row);
        } catch (RuntimeException e) {
            throw new SQLException("Could not update product", e);
        } finally {
            if (session != null) session.close();
        }
    }

    public static void delete(String id) throws SQLException {
        Session session = null;
        try {
            session = FactorySession.openSession();
            HashMap<String, Object> params = new HashMap<>();
            params.put("id_producto", id);
            List<Productos> matches = session.findAll(Productos.class, params);
            if (!matches.isEmpty()) session.delete(matches.get(0));
        } catch (RuntimeException e) {
            throw new SQLException("Could not delete product", e);
        } finally {
            if (session != null) session.close();
        }
    }
}
