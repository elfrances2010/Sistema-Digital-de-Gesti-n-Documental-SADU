package com.sadu.config;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * Clase encargada de establecer la conexión con la base de datos.
 */
public class Conexion {

    // URL de conexión a la base de datos MySQL
    private static final String URL = "jdbc:mysql://localhost:3306/sadu_apis?useSSL=false&serverTimezone=UTC";

    // Usuario de MySQL
    private static final String USER = "root";

    // Contraseña de MySQL
    private static final String PASSWORD = "";

    /**
     * Método que retorna una conexión activa a la base de datos.
     *
     * @return objeto Connection
     * @throws Exception si ocurre un error al conectar
     */
    public static Connection getConnection() throws Exception {

        // Cargar el driver JDBC de MySQL
        Class.forName("com.mysql.cj.jdbc.Driver");

        // Retornar la conexión creada
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}