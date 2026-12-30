package edu.upc.dsa.util;

import edu.upc.dsa.db.orm.FactorySession;
import edu.upc.dsa.db.orm.Session;
import edu.upc.dsa.db.orm.dao.IPlayerDAO;
import edu.upc.dsa.db.orm.dao.PlayerDAOImpl;
import edu.upc.dsa.db.orm.model.Inventario;
import edu.upc.dsa.db.orm.model.Jugadores;
import edu.upc.dsa.db.orm.model.Productos;
import edu.upc.dsa.domain.models.User;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;

public class UserDAO {
    private static final IPlayerDAO PLAYERS = new PlayerDAOImpl();

    public static void insert(User user) throws SQLException {
        try {
            PLAYERS.addPlayer(user.getUsername(), user.getEmail(), user.getPassword());
        } catch (RuntimeException e) {
            throw new SQLException("Could not insert user", e);
        }
    }

    public static User find(String username, String password) throws SQLException {
        Session session = null;
        try {
            session = FactorySession.openSession();
            HashMap<String, Object> params = new HashMap<>();
            params.put("username", username);
            if (password != null) params.put("password", password);
            List<Jugadores> matches = session.findAll(Jugadores.class, params);
            if (matches.isEmpty()) return null;
            Jugadores player = matches.get(0);
            return new User(player.getUsername(), player.getEmail(), null, player.getDinero());
        } catch (RuntimeException e) {
            throw new SQLException("Could not find user", e);
        } finally {
            if (session != null) session.close();
        }
    }

    public static HashMap<String, Integer> inventario(String username) throws SQLException {
        Session session = null;
        try {
            session = FactorySession.openSession();
            HashMap<String, Object> playerParams = new HashMap<>();
            playerParams.put("username", username);
            List<Jugadores> players = session.findAll(Jugadores.class, playerParams);
            HashMap<String, Integer> result = new HashMap<>();
            if (players.isEmpty()) return result;
            HashMap<String, Object> inventoryParams = new HashMap<>();
            inventoryParams.put("id_jugador", players.get(0).getId());
            for (Inventario row : session.findAll(Inventario.class, inventoryParams))
                result.put(row.getId_producto(), row.getCantidad());
            return result;
        } catch (RuntimeException e) {
            throw new SQLException("Could not load inventory", e);
        } finally {
            if (session != null) session.close();
        }
    }

    public static void guardarCompra(String username, double dinero, HashMap<String, Integer> items) throws SQLException {
        Session session = null;
        try {
            session = FactorySession.openSession();
            HashMap<String, Object> params = new HashMap<>();
            params.put("username", username);
            List<Jugadores> players = session.findAll(Jugadores.class, params);
            if (players.isEmpty()) throw new SQLException("User not found");
            Jugadores player = players.get(0);
            player.setDinero(dinero);
            session.update(player);

            for (java.util.Map.Entry<String, Integer> entry : items.entrySet()) {
                HashMap<String, Object> productParams = new HashMap<>();
                productParams.put("id_producto", entry.getKey());
                List<Productos> products = session.findAll(Productos.class, productParams);
                if (!products.isEmpty()) {
                    Productos product = products.get(0);
                    product.setVentas(product.getVentas() + entry.getValue());
                    session.update(product);
                }
                HashMap<String, Object> inventoryParams = new HashMap<>();
                inventoryParams.put("id_jugador", player.getId());
                inventoryParams.put("id_producto", entry.getKey());
                List<Inventario> rows = session.findAll(Inventario.class, inventoryParams);
                if (rows.isEmpty()) session.save(new Inventario(player.getId(), entry.getKey(), entry.getValue()));
                else {
                    Inventario row = rows.get(0);
                    row.setCantidad(row.getCantidad() + entry.getValue());
                    session.update(row);
                }
            }
        } catch (SQLException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new SQLException("Could not save purchase", e);
        } finally {
            if (session != null) session.close();
        }
    }

    public static HashMap<String, User> todos() throws SQLException {
        Session session = null;
        try {
            session = FactorySession.openSession();
            HashMap<String, User> result = new HashMap<>();
            for (Jugadores player : session.findAll(Jugadores.class))
                result.put(player.getUsername(), new User(player.getUsername(), null, null, 0));
            return result;
        } catch (RuntimeException e) {
            throw new SQLException("Could not list users", e);
        } finally {
            if (session != null) session.close();
        }
    }

    public static boolean delete(String username) throws SQLException {
        Session session = null;
        try {
            session = FactorySession.openSession();
            HashMap<String, Object> params = new HashMap<>();
            params.put("username", username);
            List<Jugadores> players = session.findAll(Jugadores.class, params);
            if (players.isEmpty()) return false;
            PLAYERS.deletePlayer(players.get(0).getId());
            return true;
        } catch (RuntimeException e) {
            throw new SQLException("Could not delete user", e);
        } finally {
            if (session != null) session.close();
        }
    }

    public static boolean update(User user) throws SQLException {
        Session session = null;
        try {
            session = FactorySession.openSession();
            HashMap<String, Object> params = new HashMap<>();
            params.put("username", user.getUsername());
            List<Jugadores> players = session.findAll(Jugadores.class, params);
            if (players.isEmpty()) return false;
            Jugadores old = players.get(0);
            PLAYERS.updatePlayer(old.getId(), user.getUsername(), user.getEmail(), old.getPassword(),
                    user.getDinero());
            return true;
        } catch (RuntimeException e) {
            throw new SQLException("Could not update user", e);
        } finally {
            if (session != null) session.close();
        }
    }

    public static void addRemoveItem(String username, String item, int cantidad) throws SQLException {
        Session session = null;
        try {
            session = FactorySession.openSession();
            HashMap<String, Object> playerParams = new HashMap<>();
            playerParams.put("username", username);
            List<Jugadores> players = session.findAll(Jugadores.class, playerParams);
            if (players.isEmpty()) throw new SQLException("User not found");
            int playerId = players.get(0).getId();
            HashMap<String, Object> params = new HashMap<>();
            params.put("id_jugador", playerId);
            params.put("id_producto", item);
            List<Inventario> rows = session.findAll(Inventario.class, params);
            if (rows.isEmpty()) {
                if (cantidad > 0) session.save(new Inventario(playerId, item, cantidad));
            } else {
                Inventario row = rows.get(0);
                int updated = row.getCantidad() + cantidad;
                if (updated <= 0) session.delete(row);
                else {
                    row.setCantidad(updated);
                    session.update(row);
                }
            }
        } catch (SQLException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new SQLException("Could not update inventory", e);
        } finally {
            if (session != null) session.close();
        }
    }
}
