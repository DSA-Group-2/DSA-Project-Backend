package edu.upc.dsa.services;

import edu.upc.dsa.util.DBUtils;

import java.sql.*;

public class DB {

    public static void insert() throws SQLException{

//        Connection connection = DBUtils.getConnection();
//        Statement statement1  = connection.createStatement();
//        statement1.execute("INSERT INTO jugadores (id_jugador, " +
//                "username, email, password, dinero) VALUES ('AS2','popopom', 'pedito@gmail.com', 'contr123', '1234')");
//        // i = x / 0
//        connection.close();


        Connection connection=null;
        try {
            connection = DBUtils.getConnection();

            Statement statement1  = connection.createStatement();
            statement1.execute("INSERT INTO jugadores (id_jugador, " + "username, email, password, dinero) VALUES ('AS2','popopom', 'pedito@gmail.com', 'contr123', '1234')");
            //connection.close();

        }
        catch (Exception e) {
           // ...
        }
        finally {
            connection.close();
        }

    }


    private static String getType (int type) {
        String ret = null;
        switch (type) {
            case java.sql.Types.VARCHAR:
                ret ="VARCHAR";
                break;
            case java.sql.Types.INTEGER:
                ret = "INTEGER";
                break;
            case java.sql.Types.DATE:
                ret = "DATE";
                break;

        }

        return ret;
    }


    public static void findAll()  throws Exception {
        Connection connection = null;
        try {
            connection = DBUtils.getConnection();
            Statement statement2 = connection.createStatement();
            ResultSet rs = statement2.executeQuery("SELECT *  FROM jugadores WHERE 1=1");
            // INTROSPECCIÓ BBDD
            ResultSetMetaData rsmd = rs.getMetaData();
            System.out.println("cols "+rsmd.getColumnCount());
            int i = 1;
            while (i<=rsmd.getColumnCount()) {
                System.out.println("col  "+i+" "+rsmd.getColumnName(i)+" "+
                        rsmd.getColumnType(i)+ " "+DB.getType(rsmd.getColumnType(i)));
                i++;
            }

            int id;
            String username, email, city;

            while (rs.next()) {
                id = (Integer) rs.getObject(1); // 0
                username = (String) rs.getObject(2);
                email = (String) rs.getObject(3);
                city = (String) rs.getObject(4);
                System.out.println(id+" "+username+" "+email+" "+city);

                // Per cada propietat dins de la fila:
                // while (j<=rsmd.getNumColumn()) {
                // theValue = rs.getObject(j);
                // theProperty = rsmd.getColumnName(j);
                // ObjectHelper.setter(theObject, theProperty, theValue);
                // }
            }
        } catch (Exception e) {
            //log.d ("", e)
            e.printStackTrace();
        } finally {
            connection.close();
        }
    }

    public static void main(String[] args) throws Exception {
        insert();
        findAll();
    }

}