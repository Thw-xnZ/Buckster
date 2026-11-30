/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import DAO.ArmarioDAO;
import model.Armario;
import enums.StatusArmario;
import java.util.List;

/**
 *
 * @author pablo
 */



public class TesteArmarioDAO {

    public static void main(String[] args) throws Exception {

        ArmarioDAO dao = new ArmarioDAO();

        // Cadastrar Armario Teste
        Armario armario = new Armario();

        armario.setCodigo("A-456");
        armario.setDescricao("Armário próximo à saída");
        armario.setStatus(StatusArmario.DISPONIVEL);
        armario.setCliente(null);

        dao.cadastrar(armario);

        System.out.println("Armário cadastrado!");
        System.out.println("ID gerado: " + armario.getId());
        //
        
        
        /* Consultar Armario
        Armario armario = new Armario();

        armario.setId(1);

        Armario resultado = dao.consultarById(armario);

        if (resultado != null) {

            System.out.println("Armário encontrado!");
            System.out.println("ID: " + resultado.getId());
            System.out.println("Descrição: " + resultado.getDescricao());
            System.out.println("Status: " + resultado.getStatus());

        } else {
            System.out.println("Armário não encontrado.");
        }
        */
        
        
        /* Consultar Todos os Armarios
        List<Armario> armarios = dao.consultarTodos();

        for (Armario armario : armarios) {

            System.out.println("------------------------");
            System.out.println("ID: " + armario.getId());
            System.out.println("Descrição: " + armario.getDescricao());
            System.out.println("Status: " + armario.getStatus());

            if (armario.getCliente() != null) {
                System.out.println("Cliente ID: " + armario.getCliente().getId());
            } else {
                System.out.println("Cliente: Nenhum");
            }
        }
        */
        
        
        /* Atualizar Armario
        Armario armario = new Armario();

        armario.setId(1);

        Armario resultado = dao.consultarById(armario);

        if (resultado != null) {

            resultado.setDescricao("Armário próximo à biblioteca");
            resultado.setStatus(StatusArmario.OCUPADO);

            dao.atualizar(resultado);

            System.out.println("Armário atualizado com sucesso!");

        } else {
            System.out.println("Armário não encontrado.");
        }
        */
                
        
        /* Excluir Armario
        Armario armario = new Armario();

        armario.setId(1);

        Armario resultado = dao.consultarById(armario);

        if (resultado != null) {

            dao.deletar(resultado);

            System.out.println("Armário excluído com sucesso!");

        } else {
            System.out.println("Armário não encontrado.");
        }
        */
        
    }

}
