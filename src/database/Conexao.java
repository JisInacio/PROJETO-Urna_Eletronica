
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    private static final String USER = "root";
    private static final String PASSWORD = "password";
    private static final String DATABASE = "sistema_votacao";

    private static final String URL = "jdbc:mysql://localhost:3306/" + DATABASE;

    public static Connection getConexao() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
