package Tourism;

import java.sql.Connection;
import java.sql.DriverManager;

public class dbc {
    static String dburl = "jdbc:mysql://localhost:3306/tourism1";
    static String dbuser = "root";
    static String dbpass = "";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(dburl, dbuser, dbpass);
    }
}
