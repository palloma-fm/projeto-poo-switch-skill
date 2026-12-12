package switchskillbackend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    private static final String URL = "jdbc:mysql://localhost:3306/switchskill_db";

    private static final String USUARIO = "root";

    private static final String SENHA = "sua_senha_aqui";

    public static Connection conectar() {

        try {
            Connection conexao = DriverManager.getConnection(
                    URL, USUARIO, SENHA
            );

            System.out.println("Conexão com MySQL realizada!");

            return conexao;

        } catch (SQLException e) {

            System.out.println("Erro ao conectar ao MySQL:");
            System.out.println(e.getMessage());

            return null;
        }
    }
}