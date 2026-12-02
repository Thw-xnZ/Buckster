/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import DAO.ArmarioDAO;
import DAO.OrdemReservaDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import model.Armario;
import model.Cliente;
import model.OrdemReserva;
import model.Usuario;

/**
 *
 * @author pablo
 */


public class TesteConcorrenciaExclusaoControlada {

    public static void main(String[] args)
            throws InterruptedException {

        int idArmario = 14;
        int idCliente = 6;
        int idUsuario = 5;

        boolean prioridadeCadastro = false;

        CountDownLatch primeiraOperacao = new CountDownLatch(1);

        AtomicBoolean primeiraConcluida =
                new AtomicBoolean(false);

        AtomicInteger sucessos = new AtomicInteger(0);
        AtomicInteger recusas = new AtomicInteger(0);
        AtomicInteger falhas = new AtomicInteger(0);

        Thread cadastro = new Thread(() -> {

            try {

                if (!prioridadeCadastro) {

                    primeiraOperacao.await();

                    if (!primeiraConcluida.get()) {

                        System.out.println(
                                "Cadastro nao executado: "
                                + "a primeira operacao falhou."
                        );

                        return;
                    }
                }

                cadastrarReserva(
                        idArmario,
                        idCliente,
                        idUsuario
                );

                sucessos.incrementAndGet();

                if (prioridadeCadastro) {
                    primeiraConcluida.set(true);
                }

            } catch (SQLException e) {

                if (!prioridadeCadastro
                        && "Armario não encontrado."
                                .equals(e.getMessage())) {

                    recusas.incrementAndGet();

                    System.out.println(
                            "Cadastro recusado: "
                            + e.getMessage()
                    );

                } else {

                    falhas.incrementAndGet();
                    exibirErro("Cadastro", e);
                }

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                falhas.incrementAndGet();

                System.out.println("Cadastro interrompido.");

            } catch (ClassNotFoundException | RuntimeException e) {

                falhas.incrementAndGet();

                System.out.println(
                        "Falha inesperada no cadastro: "
                        + e.getMessage()
                );

            } finally {

                if (prioridadeCadastro) {
                    primeiraOperacao.countDown();
                }
            }

        }, "Thread-Cadastro");


        Thread exclusao = new Thread(() -> {

            try {

                if (prioridadeCadastro) {

                    primeiraOperacao.await();

                    if (!primeiraConcluida.get()) {

                        System.out.println(
                                "Exclusao nao executada: "
                                + "a primeira operacao falhou."
                        );

                        return;
                    }
                }

                excluirArmario(idArmario);

                sucessos.incrementAndGet();

                if (!prioridadeCadastro) {
                    primeiraConcluida.set(true);
                }

            } catch (SQLException e) {

                if (prioridadeCadastro
                        && "O armario possui ocupacao ou vinculo com cliente."
                                .equals(e.getMessage())) {

                    recusas.incrementAndGet();

                    System.out.println(
                            "Exclusao recusada: "
                            + e.getMessage()
                    );

                } else {

                    falhas.incrementAndGet();
                    exibirErro("Exclusao", e);
                }

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                falhas.incrementAndGet();

                System.out.println("Exclusao interrompida.");

            } catch (ClassNotFoundException | RuntimeException e) {

                falhas.incrementAndGet();

                System.out.println(
                        "Falha inesperada na exclusao: "
                        + e.getMessage()
                );

            } finally {

                if (!prioridadeCadastro) {
                    primeiraOperacao.countDown();
                }
            }

        }, "Thread-Exclusao");


        System.out.println(
                "Iniciando teste controlado..."
        );

        System.out.println("Armario: " + idArmario);
        System.out.println("Cliente: " + idCliente);
        System.out.println("Usuario: " + idUsuario);

        System.out.println(
                "Prioridade: "
                + (prioridadeCadastro ? "CADASTRO" : "EXCLUSAO")
        );

        System.out.println("==============================");

        long tempoInicio = System.nanoTime();

        cadastro.start();
        exclusao.start();

        cadastro.join();
        exclusao.join();

        long tempoFim = System.nanoTime();

        double tempoSegundos =
                (tempoFim - tempoInicio) / 1_000_000_000.0;

        System.out.println("==============================");
        System.out.println("RESULTADO DO TESTE");
        System.out.println("Sucessos: " + sucessos.get());
        System.out.println("Recusas: " + recusas.get());
        System.out.println("Falhas inesperadas: " + falhas.get());

        System.out.printf(
                "Tempo total: %.3f segundos%n",
                tempoSegundos
        );

        if (primeiraConcluida.get()
                && sucessos.get() == 1
                && recusas.get() == 1
                && falhas.get() == 0) {

            System.out.println("Resultado esperado obtido!");

        } else {

            System.out.println("Resultado inesperado!");
        }
    }


    private static void cadastrarReserva(
            int idArmario,
            int idCliente,
            int idUsuario
    ) throws ClassNotFoundException, SQLException {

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

        System.out.println(
                "Cadastro - Tentando cadastrar a reserva..."
        );

        dao.cadastrar(ordem);

        System.out.println(
                "Cadastro - Reserva cadastrada! ID: "
                + ordem.getId()
        );
    }


    private static void excluirArmario(int idArmario)
            throws ClassNotFoundException, SQLException {

        ArmarioDAO dao = new ArmarioDAO();

        Armario armario = new Armario();
        armario.setId(idArmario);

        System.out.println(
                "Exclusao - Tentando excluir o armario..."
        );

        dao.deletar(armario);

        System.out.println(
                "Exclusao - Armario excluido! ID: "
                + idArmario
        );
    }


    private static void exibirErro(
            String operacao,
            SQLException e
    ) {

        System.out.println(
                operacao + " - Erro SQL inesperado."
        );

        System.out.println("Mensagem: " + e.getMessage());
        System.out.println("SQLState: " + e.getSQLState());
        System.out.println("Codigo: " + e.getErrorCode());
    }
}
