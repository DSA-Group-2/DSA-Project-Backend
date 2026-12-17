package edu.upc.dsa.util;

import edu.upc.dsa.domain.models.ForoMensaje;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ForoDAO {
    public static void insert(String username, String texto) throws SQLException {
        String sql = "INSERT INTO mensajes_foro (username, texto) VALUES (?, ?)";
        try (Connection c = DBUtils.getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, username);
            s.setString(2, texto);
            s.executeUpdate();
        }
    }

    public static List<ForoMensaje> ultimos(int limite) throws SQLException {
        String sql = "SELECT id_mensaje, username, texto, fecha FROM mensajes_foro " + "ORDER BY id_mensaje DESC LIMIT ?";
        List<ForoMensaje> res = new ArrayList<>();
        try (Connection c = DBUtils.getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, limite);
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    String fecha = r.getString("fecha");
                    if (fecha != null && fecha.length() >= 16)
                        fecha = fecha.substring(0, 16);
                    res.add(new ForoMensaje(r.getInt("id_mensaje"),
                            r.getString("username"), r.getString("texto"), fecha));
                }
            }
        }
        return res;
    }
}