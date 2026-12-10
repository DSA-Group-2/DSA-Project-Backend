package edu.upc.dsa.db;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtils {
    private static final Dotenv env = Dotenv.configure().ignoreIfMissing().load();
    public static final String DB_NAME = env.get("DB_NAME");
    public static final String DB_HOST = env.get("DB_HOST");
    public static final String DB_USER = env.get("DB_USER");
    public static final String DB_PASS = env.get("DB_PASS");
    public static final String DB_PORT = env.get("DB_PORT");

    public static String getDb() {
        return DB_NAME;
    }

    public static String getDbHost(){
        return DB_HOST;
    }

    public static String getDbUser() {
        return DB_USER;
    }

    public static String getDbPasswd() {
        return DB_PASS;
    }

    public static  String getDbPort() {
        return DB_PORT;
    }

    public static Connection getConnection() throws SQLException {
        String db = DBUtils.getDb();
        String host = DBUtils.getDbHost();
        String port = DBUtils.getDbPort();
        String user = DBUtils.getDbUser();
        String pass = DBUtils.getDbPasswd();


        return DriverManager.getConnection("jdbc:mariadb://"+host+":"+port+"/"+
                db+"?user="+user+"&password="+pass);
    }
}
