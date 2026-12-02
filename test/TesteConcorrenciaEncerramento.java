/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import DAO.OrdemReservaDAO;
import java.sql.SQLException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import model.OrdemReserva;

/**
 *
 * @author pablo
 */
public class TesteConcorrenciaEncerramento {

    public static void main(String[] args)
            throws InterruptedException {

        int idReserva = 9;

        CountDownLatch prontas = new CountDownLatch(2);
        CountDownLatch inicio = new CountDownLatch(1);

        AtomicInteger sucessos = new AtomicInteger(0);
        AtomicInteger recusas = new AtomicInteger(0);
        AtomicInteger falhas = new AtomicInteger(0);

        Thread finalizacao = new Thread(() -> {

            executarEncerramento(
                    idReserva,
                    true,
                    prontas,
                    inicio,
                    sucessos,
                    recusas,
                    falhas
            );

        }, "Finalizacao");

        Thread cancelamento = new Thread(() -> {

            executarEncerramento(
                    idReserva,
                    false,
                    prontas,
                    inicio,
                    sucessos,
                    recusas,
                    falhas
            );

        }, "Cancelamento");

        System.out.println(
                "Iniciando teste de concorrencia de encerramento..."
        );

        System.out.println("Reserva: " + idReserva);
        System.out.println("==============================");

        finalizacao.start();
        cancelamento.start();

        // Aguarda as duas threads ficarem prontas
        prontas.await();

        System.out.println("Liberando as duas operacoes...");

        long tempoInicial = System.nanoTime();

        // Libera as duas operacoes
        inicio.countDown();

        // Aguarda o encerramento das duas threads
        finalizacao.join();
        cancelamento.join();

        long tempoFinal = System.nanoTime();

        double tempoTotal =
                (tempoFinal - tempoInicial) / 1_000_000_000.0;

        System.out.println("==============================");
        System.out.println("RESULTADO DO TESTE");
        System.out.println("Sucessos: " + sucessos.get());
        System.out.println("Recusas: " + recusas.get());
        System.out.println(
                "Falhas inesperadas: " + falhas.get()
        );

        System.out.printf(
                "Tempo total: %.3f segundos%n",
                tempoTotal
        );

        if (sucessos.get() == 1
                && recusas.get() == 1
                && falhas.get() == 0) {

            System.out.println("Resultado esperado obtido!");

        } else {

            System.out.println("Resultado inesperado!");
        }
    }

    private static void executarEncerramento(
            int idReserva,
            boolean finalizar,
            CountDownLatch prontas,
            CountDownLatch inicio,
            AtomicInteger sucessos,
            AtomicInteger recusas,
            AtomicInteger falhas) {

        String operacao = finalizar
                ? "Finalizacao"
                : "Cancelamento";

        // Informa que a thread chegou ao ponto de partida
        prontas.countDown();

        try {

            // Aguarda a liberacao simultanea
            inicio.await();

            OrdemReservaDAO dao = new OrdemReservaDAO();

            OrdemReserva o = new OrdemReserva();
            o.setId(idReserva);

            System.out.println(
                    operacao
                    + " - Tentando encerrar a reserva..."
            );

            if (finalizar) {

                dao.finalizar(o);

            } else {

                dao.cancelar(o);
            }

            sucessos.incrementAndGet();

            System.out.println(
                    operacao
                    + " - Reserva encerrada com sucesso!"
            );

            System.out.println(
                    operacao
                    + " - Status: " + o.getStatus()
            );

            System.out.println(
                    operacao
                    + " - Data de devolucao: "
                    + o.getDataDevolucao()
            );

        } catch (SQLException e) {

            if ("A reserva nao esta ativa."
                    .equals(e.getMessage())) {

                recusas.incrementAndGet();

                System.out.println(
                        operacao + " recusada: "
                        + e.getMessage()
                );

            } else {

                falhas.incrementAndGet();

                System.out.println(
                        operacao + " - Falha SQL inesperada: "
                        + e.getMessage()
                );

                System.out.println(
                        "SQLState: " + e.getSQLState()
                );

                System.out.println(
                        "Codigo do erro: " + e.getErrorCode()
                );
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            falhas.incrementAndGet();

            System.out.println(
                    operacao + " - Thread interrompida."
            );

        } catch (ClassNotFoundException | RuntimeException e) {

            falhas.incrementAndGet();

            System.out.println(
                    operacao + " - Falha inesperada: "
                    + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
