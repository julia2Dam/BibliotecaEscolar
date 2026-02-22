package com.julia.biblioteca.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // DATOS DE CONEXIÓN     
    private static final String SERVER = "localhost:3306";// Si el PC del examen usa otro puerto, cambia el 3306.
    private static final String DB_NAME = "biblioteca"; // nombre bbdd creada en workbench
    private static final String USER = "root";
    private static final String PASS = "root"; // Si la contraseña de root es vacía, pon "" en PASS.
    
    // URL con parámetros de compatibilidad
    private static final String URL = "jdbc:mysql://" + SERVER + "/" + DB_NAME 
            + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    // Instancia única (Patrón Singleton)
    private static Connection conexion = null;

    //Método para obtener la conexión única.
    public static Connection getConnection() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conexion = DriverManager.getConnection(URL, USER, PASS);
                System.out.println("LOG: Conexión establecida con éxito.");
            } catch (ClassNotFoundException e) {
                System.err.println("ERROR: Driver MySQL no encontrado en el Classpath.");
                e.printStackTrace();
            }
        }
        return conexion;
    }

     //Método para cerrar la conexión. 
    public static void closeConnection() {
        if (conexion != null) {
            try {
                conexion.close();
                System.out.println("LOG: Conexión cerrada correctamente.");
            } catch (SQLException e) {
                System.err.println("ERROR: No se pudo cerrar la conexión.");
                e.printStackTrace();
            }
        }
    }
}