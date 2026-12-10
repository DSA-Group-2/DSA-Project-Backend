package edu.upc.dsa.db;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DBInsert {
    private DBInsert() {
        /* This utility class should not be instantiated */
    }

    public static void insert() throws SQLException {
        Connection connection = DBUtils.getConnection();

        String theQuery = "INSERT INTO user (username, mail, password, money) VALUES (?, ?, ?, ?)";
        // log.debug

        PreparedStatement statement1  =  connection.prepareStatement(theQuery);
        statement1.setString(1, "Kakita");
        statement1.setString(2, "Kakita@kakita.kaka;");
        statement1.setString(3, "Kaka1234");
        statement1.setInt(4, 1000);

        // a = b / 0  - null.method();

        /// NULLPOINTER ??
        statement1.execute();
        /// NULLPOINTER ??


        connection.close();

    }

    public static void main(String[] args) {
        try {
            insert();
        } catch (SQLException ex) {
            System.err.println("SQLException caught: " + ex.getMessage());

        }
    }
}
