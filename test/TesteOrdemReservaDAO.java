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
        cliente.setId(1);
        
        Usuario usuario = new Usuario();
        usuario.setId(2);
        
        Armario armario = new Armario();
        armario.setId(1);
        
        ordem.setCliente(Cliente);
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
        
        OrdemReserva resultado = dao.consultarById(ordem);
        
        if (resultado != null) {
        
            System.out.println("Reserva encontrada!");
            System.out.println("ID: " + resultado.getId());
            System.out.println("Cliente: " + resultado.getCliente().getNome());
            System.out.println("Armario: " + resultado.getArmario().getDescricao);
            System.out.println("Usuario: " + resultado.getUsuario().getNome());
            System.out.println("Status: " + resultado.getStatus());
            System.out.println("Data de Inicio: " + resultado.getDataInicio());
            System.out.println("Prazo final: " + resultado.getDataFim());
        } else {
            System.out.println("Reserva não encontrada.");
        }
        */
        
        
        /* Consultar Todas as Reservas
        List<OrdemReserva> ordens = dao.consultarTodos();
        
        for (OrdemReserva ordem : ordens) {
        
            System.out.println("---------------------");
            System.out.println("ID: " + ordem.getId());
            System.out.println("Cliente: " + ordem.getCliente().getNome());
            System.out.println("Armario: " + ordem.getArmario().getDescricao);
            System.out.println("Usuario: " + ordem.getUsuario().getNome());
            System.out.println("Status: " + ordem.getStatus());
            System.out.println("Data de Inicio: " + ordem.getDataInicio());
            System.out.println("Prazo final: " + ordem.getDataFim());
        }
        */
        
        
        /* Atualizar OrdemReserva
        OrdemReserva ordem = new OrdemReserva();
        
        ordem.setId(1);
        
        OrdemReserva resultado = dao.consultarById(ordem);
        
        if (resultado != null) {
        
            resultado.setStatus(StatusReserva.CANCELADO);
            resultado.setDataInicio(LocalDate.now());
            resultado.setDataFim(LocalDate.now().plusDays(10));
        
            dao.atualizar(resultado);
        
            System.out.println("Reserva atualizada com sucesso!");
        } else {
            System.out.println("Reserva não encontrada");
       }
        */
        
        
        /* Excluir OrdemReserva
        OrdemREserva ordem = new OrdemReserva();
        
        ordem.setId(1);
        
        OrdemReserva resultado = dao.consultarById(ordem);
        
        if (resultado != null) {
        
            dao.deletar(resultado);
        
            System.out.println("Reserva excluída com sucesso!");
        } else {
            System.out.println("Reserva não encontrada.");
        }
        */
        
        /* Teste com tabelas simultaneas (Reserva e Armarios)
        Cliente cliente = new Cliente();
        cliente.setId(1);

        Usuario usuario = new Usuario();
        usuario.setId(2);

        Armario armario = new Armario();
        armario.setId(3);

        OrdemReserva ordem = new OrdemReserva();

        ordem.setCliente(cliente);
        ordem.setUsuario(usuario);
        ordem.setArmario(armario);
        ordem.setDataInicio(LocalDate.now());
        ordem.setDataFim(LocalDate.now().plusDays(7));

        OrdemReservaDAO dao = new OrdemReservaDAO();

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
        
        
        /*
        
        */
    }
}
