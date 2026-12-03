package it.edu.cannizzaro.quartab25.magazzino;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/magazzinofrocio";
    private static final String USER = "root";
    private static final String PASSWORD = "";   // <-- metti qui la password di HeidiSQL (vuota se non ce l'hai)

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
