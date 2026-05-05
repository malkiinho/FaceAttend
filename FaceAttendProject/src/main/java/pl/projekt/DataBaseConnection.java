package pl.projekt;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataBaseConnection{

    public static Connection connect(){
        Connection conn = null;
        String url = "jdbc:mysql://yamanote.proxy.rlwy.net:32591/railway"; 
        String username = "root";
        String password = "VdzWPvrCqXDhNtVXlfOWIyetApDBrdqe";
        try{
            conn = DriverManager.getConnection(url, username, password);
         //   System.out.println("Connected successfully!");

        }
        catch(SQLException e){
            System.out.println("Connection failed!");
            e.printStackTrace();
        }

        return conn;
    }

}