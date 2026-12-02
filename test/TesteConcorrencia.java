/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import DAO.OrdemReservaDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import model.Armario;
import model.Cliente;
import model.OrdemReserva;
import model.Usuario;

public class TesteConcorrencia {

    public static void main(String[] args) {

        // Identificadores utilizados no teste
        int idArmario = 10;
        int idClienteA = 4;
        int idClienteB = 6;
        int idUsuario = 5;

        // Sincronizacao das threads
        CountDownLatch prontas = new CountDownLatch(2);
        CountDownLatch inicio = new CountDownLatch(1);

        // Contadores dos resultados
        AtomicInteger sucessos = new AtomicInteger(0);
        AtomicInteger recusas = new AtomicInteger(0);
        AtomicInteger falhas = new AtomicInteger(0);

        // Primeira solicitacao
        Thread threadA = new Thread(() -> {

            solicitarReserva(
                    idArmario,
                    idClienteA,
                    idUsuario,
                    prontas,
                    inicio,
                    sucessos,
                    recusas,
                    falhas
            );

        }, "Solicitacao A");

        // Segunda solicitacao
        Thread threadB = new Thread(() -> {

            solicitarReserva(
                    idArmario,
                    idClienteB,
                    idUsuario,
                    prontas,
                    inicio,
                    sucessos,
                    recusas,
                    falhas
            );

        }, "Solicitacao B");

        try {

            System.out.println("Iniciando teste de concorrencia...");

            threadA.start();
            threadB.start();

            // Aguarda ambas as threads estarem prontas
            prontas.await();

            System.out.println("Liberando as duas solicitacoes...");

            // Libera as duas threads
            inicio.countDown();

            // Aguarda a conclusao das solicitacoes
            threadA.join();
            threadB.join();

            // Apresenta os resultados
            System.out.println("==============================");
            System.out.println("RESULTADO DO TESTE");
            System.out.println("Sucessos: " + sucessos.get());
            System.out.println("Recusas: " + recusas.get());
            System.out.println("Falhas inesperadas: " + falhas.get());

            if (sucessos.get() == 1
                    && recusas.get() == 1
                    && falhas.get() == 0) {

                System.out.println("Resultado esperado obtido!");

            } else {

                System.out.println("FALHA: Resultado inesperado!");
            }

        } catch (InterruptedException e) {

            threadA.interrupt();
            threadB.interrupt();

            Thread.currentThread().interrupt();

            System.out.println("Teste interrompido.");
        }
    }

    private static void solicitarReserva(
            int idArmario,
            int idCliente,
            int idUsuario,
            CountDownLatch prontas,
            CountDownLatch inicio,
            AtomicInteger sucessos,
            AtomicInteger recusas,
            AtomicInteger falhas) {

        String solicitacao = Thread.currentThread().getName();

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

        // Informa que a thread esta preparada
        prontas.countDown();

        try {

            // Aguarda a liberacao do teste
            inicio.await();

            LocalDate hoje = LocalDate.now();

            ordem.setDataInicio(hoje);
            ordem.setDataFim(hoje.plusDays(7));

            System.out.println(solicitacao
                    + " - Tentando reservar para o cliente "
                    + idCliente);

            dao.cadastrar(ordem);

            sucessos.incrementAndGet();

            System.out.println(solicitacao
                    + " - Reserva cadastrada! ID: "
                    + ordem.getId());

        } catch (SQLException e) {

            if ("Armario indisponivel para reserva."
                    .equals(e.getMessage())) {

                recusas.incrementAndGet();

                System.out.println(solicitacao
                        + " - Reserva recusada: "
                        + e.getMessage());

            } else {

                falhas.incrementAndGet();

                System.out.println(solicitacao
                        + " - Erro SQL inesperado: "
                        + e.getMessage());

                System.out.println("SQLState: " + e.getSQLState());
                System.out.println("Codigo: " + e.getErrorCode());
            }

        } catch (ClassNotFoundException | RuntimeException e) {

            falhas.incrementAndGet();

            System.out.println(solicitacao
                    + " - Falha inesperada: "
                    + e.getMessage());

        } catch (InterruptedException e) {

            falhas.incrementAndGet();

            Thread.currentThread().interrupt();

            System.out.println(solicitacao
                    + " - Execucao interrompida.");
        }
    }
}
