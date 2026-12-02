/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import DAO.OrdemReservaDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import model.Armario;
import model.Cliente;
import model.OrdemReserva;
import model.Usuario;

/**
 *
 * @author pablo
 */

public class TesteBloqueio {

    public static void main(String[] args) {

        int idArmario = 10;
        int idCliente = 6;
        int idUsuario = 5;

        OrdemReservaDAO dao = new OrdemReservaDAO();

        Armario armario = new Armario();
        armario.setId(idArmario);

        Cliente cliente = new Cliente();
        cliente.setId(idCliente);

        Usuario usuario = new Usuario();
        usuario.setId(idUsuario);

        OrdemReserva ordem = new OrdemReserva();

        ordem.setArmario(armario);
        ordem.setCliente(cliente);
        ordem.setUsuario(usuario);

        LocalDate hoje = LocalDate.now();

        ordem.setDataInicio(hoje);
        ordem.setDataFim(hoje.plusDays(7));

        System.out.println("Iniciando teste de bloqueio...");
        System.out.println("Armario: " + idArmario);
        System.out.println("Cliente solicitante: " + idCliente);
        System.out.println("Usuario responsavel: " + idUsuario);

        System.out.println("\nTentando cadastrar a reserva...");

        long inicio = System.nanoTime();

        try {

            dao.cadastrar(ordem);

            System.out.println("FALHA: Reserva cadastrada indevidamente!");
            System.out.println("ID gerado: " + ordem.getId());

        } catch (SQLException e) {

            if ("Armario indisponivel para reserva."
                    .equals(e.getMessage())) {

                System.out.println("Reserva recusada corretamente.");
                System.out.println("Motivo: " + e.getMessage());
                System.out.println("Resultado esperado obtido!");

            } else {

                System.out.println("FALHA: Erro SQL inesperado.");
                System.out.println("Mensagem: " + e.getMessage());
                System.out.println("SQLState: " + e.getSQLState());
                System.out.println("Codigo: " + e.getErrorCode());
            }

        } catch (ClassNotFoundException | RuntimeException e) {

            System.out.println("FALHA: Erro inesperado.");
            System.out.println("Mensagem: " + e.getMessage());

        } finally {

            long fim = System.nanoTime();

            double tempoSegundos =
                    (fim - inicio) / 1_000_000_000.0;

            System.out.println("==============================");

            System.out.printf(
                    "Tempo total da solicitacao: %.3f segundos%n",
                    tempoSegundos
            );
        }
    }
}
