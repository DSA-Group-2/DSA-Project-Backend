package edu.upc.dsa.domain.models;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

public class User {

    private String username;
    private String email;
    private String password;
    private double dinero;
    private List<Order> ordersUser = new LinkedList<>();
    private HashMap<String, Integer> inventario = new HashMap<>();

    public User() {}

    public User(String username, String email, String password, double dinero) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.dinero = dinero;
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public double getDinero() { return dinero; }
    public HashMap<String, Integer> getInventario() { return inventario; }
    public List<Order> getUserOrders() { return ordersUser; }

    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setDinero(double dinero) { this.dinero = dinero; }

    public void addProductoInventario(String idProducto, int cantidad) {
        inventario.merge(idProducto, cantidad, Integer::sum);
    }

    public int numOrders() { return ordersUser.size(); }
    public void addOrder(Order order) { ordersUser.add(order); }

    @Override
    public String toString() {
        return "User[username=" + username + ", email=" + email + "]";
    }
}