/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import DAO.OrdemReservaDAO;
import model.OrdemReserva;
import model.Cliente;
import model.Usuario;
import model.Armario;
import enums.StatusReserva;
import java.time.LocalDate;
import java.util.List;
import java.sql.SQLException;


/**
 *
 * @author pablo
 */
public class TesteOrdemReservaDAO {

    public static void main(String[] args) throws Exception {

        OrdemReservaDAO dao = new OrdemReservaDAO();

        /* Cadastrar OrdemReserva Teste
        OrdemReserva ordem = new OrdemReserva();

        Cliente cliente = new Cliente();
        cliente.setId(4);

        Usuario usuario = new Usuario();
        usuario.setId(5);

        Armario armario = new Armario();
        armario.setId(18);

        ordem.setCliente(cliente);
        ordem.setUsuario(usuario);
        ordem.setArmario(armario);

        ordem.setStatus(StatusReserva.RESERVADO);
        ordem.setDataInicio(LocalDate.now());
        ordem.setDataFim(LocalDate.now().plusDays(7));

        dao.cadastrar(ordem);

        System.out.println("Reserva cadastrada com sucesso!");
        System.out.println("ID gerado: " + ordem.getId());
        */


        /* Consultar OrdemReserva
        OrdemReserva ordem = new OrdemReserva();
        ordem.setId(1);

        try {
            OrdemReserva resultado = dao.consultarById(ordem);

            if (resultado != null) {
                System.out.println("ID: " + resultado.getId());
                System.out.println("Status: " + resultado.getStatus());
                System.out.println("Data inicial: " + resultado.getDataInicio());
                System.out.println("Data final: " + resultado.getDataFim());
                System.out.println("Data de devolucao: " + resultado.getDataDevolucao());
            } else {
                System.out.println("Reserva nao encontrada.");
            }

        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        */


        /* Consultar Todas as Reservas
        try {
            List<OrdemReserva> ordens = dao.consultarTodos();

            for (OrdemReserva ordem : ordens) {
                System.out.println("ID: " + ordem.getId());
                System.out.println("Status: " + ordem.getStatus());
                System.out.println("Data inicial: " + ordem.getDataInicio());
                System.out.println("Data final: " + ordem.getDataFim());
                System.out.println("Data de devolucao: " + ordem.getDataDevolucao());
                System.out.println("----------------------------");
            }

        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        */


        /* Atualizar OrdemReserva
        OrdemReserva ordem = new OrdemReserva();

        ordem.setId(6);
        ordem.setDataFim(LocalDate.now().plusDays(30));

        try {
            dao.atualizar(ordem);

            System.out.println("Reserva atualizada com sucesso!");
            System.out.println("ID da Reserva: " + ordem.getId());
            System.out.println("Nova Data final: " + ordem.getDataFim());

        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        */

        /*
        // Teste com tabelas simultaneas (Reserva e Armarios)
        Cliente cliente = new Cliente();
        cliente.setId(6);

        Usuario usuario = new Usuario();
        usuario.setId(5);

        Armario armario = new Armario();
        armario.setId(2);

        OrdemReserva ordem = new OrdemReserva();

        ordem.setCliente(cliente);
        ordem.setUsuario(usuario);
        ordem.setArmario(armario);
        ordem.setDataInicio(LocalDate.now());
        ordem.setDataFim(LocalDate.now().plusDays(7));


        try {
            dao.cadastrar(ordem);

            System.out.println("Reserva cadastrada com sucesso!");
            System.out.println("ID da reserva: " + ordem.getId());
            System.out.println("Status da reserva: " + ordem.getStatus());
            System.out.println("Status do armario: " + ordem.getArmario().getStatus());
            System.out.println("ID do cliente vinculado: " + ordem.getArmario().getCliente().getId());

        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        */

        /* Finalizar uma reserva
        OrdemReserva ordem = new OrdemReserva();
        ordem.setId(7);

        try {

            dao.finalizar(ordem);

            System.out.println("Reserva finalizada com sucesso!");
            System.out.println("ID da reserva: " + ordem.getId());
            System.out.println("Status: " + ordem.getStatus());
            System.out.println("Data de devolucao: " + ordem.getDataDevolucao());

        } catch (ClassNotFoundException | SQLException e) {

            System.out.println("Erro: " + e.getMessage());
        }
        */

        /* Cancelar uma reserva
        OrdemReserva ordem = new OrdemReserva();
        ordem.setId(5);

        try {
            dao.cancelar(ordem);

            System.out.println("Reserva cancelada com sucesso!");
            System.out.println("ID da reserva: " + ordem.getId());
            System.out.println("Status: " + ordem.getStatus());
            System.out.println("Data de devolucao: " + ordem.getDataDevolucao());
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        */

    }
}
