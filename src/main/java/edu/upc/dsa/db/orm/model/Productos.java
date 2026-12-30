package edu.upc.dsa.db.orm.model;

public class Productos {
    private String id_producto;
    private String nombre;
    private double precio;
    private String imagen;
    private int ventas;

    public Productos() {}
    public Productos(String id_producto, String nombre, double precio, String imagen, int ventas) {
        this.id_producto = id_producto;
        this.nombre = nombre;
        this.precio = precio;
        this.imagen = imagen;
        this.ventas = ventas;
    }
    public Productos(String id_producto, int ventas) {
        this.id_producto = id_producto;
        this.ventas = ventas;
    }
    public String getId_producto() { return id_producto; }
    public void setId_producto(String id_producto) { this.id_producto = id_producto; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public int getVentas() { return ventas; }
    public void setVentas(int ventas) { this.ventas = ventas; }
}
