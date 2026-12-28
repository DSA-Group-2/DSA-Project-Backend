package edu.upc.dsa.db.orm.model;

public class Jugadores {
    private int id;
    private String username;
    private String email;
    private String password;
    private double dinero;

    public Jugadores() {
    }

    public Jugadores(String username, String email, String pass) {
        this.id = 0;
        this.username = username;
        this.email = email;
        this.password = pass;
        this.dinero = 0.0;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setDinero(int dinero) {
        this.dinero = dinero;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public double getDinero() {
        return dinero;
    }
}
