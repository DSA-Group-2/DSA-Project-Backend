package edu.upc.dsa.domain.models;

public class ForoMensaje {
    private int id;
    private String username;
    private String texto;
    private String fecha;

    public ForoMensaje() {}

    public ForoMensaje(int id, String username, String texto, String fecha) {
        this.id = id; this.username = username; this.texto = texto; this.fecha = fecha;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getTexto() { return texto; }
    public String getFecha() { return fecha; }

    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setTexto(String texto) { this.texto = texto; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}
