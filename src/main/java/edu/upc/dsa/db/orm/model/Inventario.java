package edu.upc.dsa.db.orm.model;

public class Inventario {
    private int id_jugador;
    private String id_producto;
    private int cantidad;

    public Inventario() {}

    public Inventario(int id_jugador, String id_producto, int cantidad) {
        this.id_jugador = id_jugador;
        this.id_producto = id_producto;
        this.cantidad = cantidad;
    }

    public int getId_jugador() { return id_jugador; }
    public void setId_jugador(int id_jugador) { this.id_jugador = id_jugador; }
    public String getId_producto() { return id_producto; }
    public void setId_producto(String id_producto) { this.id_producto = id_producto; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
