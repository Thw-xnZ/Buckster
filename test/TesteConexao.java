/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import util.Conexao;

/**
 *
 * @author pablo
 */


public class TesteConexao {

    public static void main(String[] args) {

        System.out.println("Iniciando teste de conexoes independentes...");

        try (Connection conA = Conexao.getConexaoMySQL();
             Connection conB = Conexao.getConexaoMySQL()) {

            long idA = consultarIdConexao(conA);
            long idB = consultarIdConexao(conB);

            boolean validaA = conA.isValid(5);
            boolean validaB = conB.isValid(5);

            System.out.println("\n=== CONEXAO A ===");
            System.out.println("ID da conexao: " + idA);
            System.out.println("Conexao valida: " + validaA);
            System.out.println("Banco: " + conA.getCatalog());
            System.out.println("AutoCommit: " + conA.getAutoCommit());

            System.out.println("\n=== CONEXAO B ===");
            System.out.println("ID da conexao: " + idB);
            System.out.println("Conexao valida: " + validaB);
            System.out.println("Banco: " + conB.getCatalog());
            System.out.println("AutoCommit: " + conB.getAutoCommit());

            System.out.println("\n=== RESULTADO ===");

            if (validaA && validaB && idA != idB
                    && "buckster_ioo".equals(conA.getCatalog())
                    && "buckster_ioo".equals(conB.getCatalog())
                    && conA.getAutoCommit()
                    && conB.getAutoCommit()) {

                System.out.println("Conexoes independentes confirmadas!");
                System.out.println("Resultado esperado obtido!");

            } else {

                System.out.println("FALHA: Resultado inesperado!");
            }

        } catch (ClassNotFoundException | SQLException e) {

            System.out.println("Erro durante o teste:");
            e.printStackTrace();
        }
    }

    private static long consultarIdConexao(Connection con)
            throws SQLException {

        String sql = "select connection_id()";

        try (PreparedStatement comando = con.prepareStatement(sql);
             ResultSet rs = comando.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1);
            }

            throw new SQLException("Nao foi possivel identificar a conexao.");
        }
    }
}
