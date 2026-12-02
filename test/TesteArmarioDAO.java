/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import DAO.ArmarioDAO;
import model.Armario;
import model.Cliente;
import enums.StatusArmario;
import java.util.List;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

/**
 *
 * @author pablo
 */



public class TesteArmarioDAO {

    public static void main(String[] args) throws Exception {

        ArmarioDAO dao = new ArmarioDAO();

        /* Cadastrar Armario Teste
        Armario armario = new Armario();

        armario.setCodigo("A-TESTEC8");
        armario.setDescricao("Armario para teste");

        try {

               dao.cadastrar(armario);

               System.out.println("Armario cadastrado com sucesso!");
               System.out.println("ID gerado: " + armario.getId());
               System.out.println("Codigo: " + armario.getCodigo());
               System.out.println("Descricao: " + armario.getDescricao());
               System.out.println("Status: " + armario.getStatus());
               System.out.println("Cliente: " + armario.getCliente());

           } catch (ClassNotFoundException | SQLException e) {
               System.out.println("Erro: " + e.getMessage());
           }
        */


        // Consultar Armario
        Armario armario = new Armario();

        armario.setId(10);

        try {

            Armario consultado = dao.consultarById(armario);

            if (consultado != null) {

                System.out.println("Armario encontrado com sucesso!");

                System.out.println("ID: " + consultado.getId());
                System.out.println("Codigo: " + consultado.getCodigo());
                System.out.println("Descricao: " + consultado.getDescricao());
                System.out.println("Status: " + consultado.getStatus());
                System.out.println("Cliente: " + consultado.getCliente());

            } else {

                System.out.println("FALHA: Armario nao encontrado!");
            }

        } catch (ClassNotFoundException | SQLException e) {

            System.out.println("Erro: " + e.getMessage());
        }
        //


        /* Consultar Todos os Armarios
        try {

        List<Armario> larm = dao.consultarTodos();

        int disponiveis = 0;
        int ocupados = 0;

        System.out.println("Listagem dos armarios:!");
        System.out.println("------------------------------");

        for (Armario arm : larm) {

            System.out.println("ID: " + arm.getId());
            System.out.println("Codigo: " + arm.getCodigo());
            System.out.println("Status: " + arm.getStatus());

            if (arm.getStatus() == StatusArmario.DISPONIVEL) {

                disponiveis++;

            } else if (arm.getStatus() == StatusArmario.OCUPADO) {

                ocupados++;
            }

            System.out.println("------------------------------");
        }

        System.out.println("Total de armarios: " + larm.size());
        System.out.println("Disponiveis: " + disponiveis);
        System.out.println("Ocupados: " + ocupados);

        if (disponiveis + ocupados == larm.size()) {

            System.out.println("Todos os status foram reconhecidos!");

        } else {

            System.out.println("FALHA: Status nao reconhecido!");
        }

        } catch (ClassNotFoundException | SQLException e) {

            System.out.println("Erro: " + e.getMessage());
        }
        */


        /* Atualizar Armario
        Armario armario = new Armario();

        armario.setId(1);
        armario.setCodigo("A-122");
        armario.setDescricao("Armario proximo ao predio 1");

        try {

            dao.atualizar(armario);

            System.out.println("Armario atualizado com sucesso!");

            Armario atualizado = dao.consultarById(armario);

            System.out.println("ID: " + atualizado.getId());
            System.out.println("Codigo: " + atualizado.getCodigo());
            System.out.println("Descricao: " + atualizado.getDescricao());
            System.out.println("Status: " + atualizado.getStatus());

             if (atualizado.getCliente() != null) {
            System.out.println("ID do cliente: " + atualizado.getCliente().getId());
            } else {
                System.out.println("Cliente: null");
            }

        } catch (ClassNotFoundException | SQLException e) {

            System.out.println("Erro: " + e.getMessage());
        }
        */


        /* Excluir Armario
        Armario armario = new Armario();

        armario.setId(11);

        try {

            Armario original = dao.consultarById(armario);

            if (original == null) {
                System.out.println("Armario nao encontrado.");
                return;
            }

            System.out.println("Dados antes da exclusao:");
            System.out.println("ID: " + original.getId());
            System.out.println("Codigo: " + original.getCodigo());
            System.out.println("Status: " + original.getStatus());
            System.out.println("Cliente: " + original.getCliente());

            dao.deletar(armario);

            System.out.println("------------------------------");
            System.out.println("Armario excluido com sucesso!");

            Armario excluido = dao.consultarById(armario);

            if (excluido == null) {
                System.out.println("Armario nao existe mais no banco.");
            } else {
                System.out.println("FALHA: Armario ainda existe no banco!");
            }

        } catch (ClassNotFoundException | SQLException e) {

            System.out.println("Erro: " + e.getMessage());
        }
        */

    }

}
