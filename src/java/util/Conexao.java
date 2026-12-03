/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author pablo
 */
public class Conexao {
    
    public static Connection getConexaoMySQL() throws ClassNotFoundException, SQLException {
        String url = System.getenv("BUCKSTER_DB_URL");
        String user = System.getenv("BUCKSTER_DB_USER");
        String password = System.getenv("BUCKSTER_DB_PASSWORD");
        if (url == null || url.isBlank() || user == null || user.isBlank()
                || password == null) {
            throw new SQLException("Configuracao externa do banco incompleta.", "08001");
        }
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(url, user, password);
    }
}
