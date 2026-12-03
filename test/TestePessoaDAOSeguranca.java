/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import DAO.PessoaDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import model.Usuario;
import util.Conexao;
import util.SenhaUtil;
import java.util.Locale;
import DAO.OrdemReservaDAO;
import java.util.List;
import java.util.Objects;
import model.OrdemReserva;
import model.Cliente;
import java.util.HashSet;
import java.util.Set;

/**
 *
 * @author pablo
 */

public class TestePessoaDAOSeguranca {

    private static int aprovados = 0;
    private static int reprovados = 0;

    private static final PessoaDAO dao = new PessoaDAO();

    private static boolean execucaoAutorizada = false;

    private static final int TOTAL_TESTES_ESPERADOS = 25;

    public static void main(String[] args) throws Exception {

        System.out.println(
                "Iniciando testes de seguranca do PessoaDAO...");

        // Impedir a execucao antes da autorizacao definitiva.

        if (!execucaoAutorizada) {

            System.out.println(
                    "Execucao dos testes ainda nao autorizada.");

            exibirResumo(false);

            return;
        }

        boolean execucaoConcluida = false;

        Throwable erroOriginal = null;

        try {

        // Executar as validacoes preventivas.

        validarAmbienteExecucao();

        validarEstadoInicial();

        // Cenarios de cadastro ja executados e aprovados.

        // testarCadastroValido();
        // testarSenhasInvalidas();
        // testarDuplicidades();

        // Executar os cenarios de consulta.

        testarConsultas();

        // Executar os cenarios de atualizacao protegida.

        testarAtualizacoes();

        // Executar os cenarios de regressao.

        testarRegressao();

        // Revalidar o estado dos registros apos os testes.

        validarEstadoInicial();

        execucaoConcluida = true;

    } catch (Exception | Error ex) {

            erroOriginal = ex;

            throw ex;

        } finally {

            try {

                exibirResumo(execucaoConcluida);

            } catch (Exception | Error ex) {

                if (erroOriginal != null) {

                    if (erroOriginal != ex) {

                        erroOriginal.addSuppressed(ex);
                    }

                } else {

                    throw ex;
                }
            }
        }

        // Impedir o encerramento normal com resultado inconsistente.

        if (aprovados != TOTAL_TESTES_ESPERADOS
                || reprovados != 0) {

            throw new IllegalStateException(
                    "Contabilizacao final dos testes inconsistente.");
        }
    }

    private static void validarAmbienteExecucao() throws ClassNotFoundException, SQLException {

        String sql = "select DATABASE() as banco, "
                + "@@port as porta, "
                + "@@SESSION.foreign_key_checks as chaves_estrangeiras";

        try (Connection con = Conexao.getConexaoMySQL();
                PreparedStatement comando = con.prepareStatement(sql);
                ResultSet rs = comando.executeQuery()) {

            if (!rs.next()) {
                throw new SQLException(
                        "Nao foi possivel identificar o ambiente de execucao.");
            }

            String banco = rs.getString("banco");
            int porta = rs.getInt("porta");
            int chavesEstrangeiras = rs.getInt("chaves_estrangeiras");

            if (!"buckster_ioo".equals(banco)) {
                throw new IllegalStateException(
                        "Banco de dados incorreto para os testes.");
            }

            if (porta != 3307) {
                throw new IllegalStateException(
                        "Porta do servidor diferente da esperada.");
            }

            if (chavesEstrangeiras != 1) {
                throw new IllegalStateException(
                        "Verificacao de chaves estrangeiras desabilitada.");
            }

            System.out.println();
            System.out.println("===== AMBIENTE DE EXECUCAO =====");
            System.out.println("Banco: " + banco);
            System.out.println("Porta: " + porta);
            System.out.println("Chaves estrangeiras: habilitadas");
            System.out.println("Ambiente de execucao validado.");
        }
    }

    private static void validarEstadoInicial() throws ClassNotFoundException, SQLException {

        int pessoas = contarRegistros("pessoa");
        int clientes = contarRegistros("cliente");
        int usuarios = contarRegistros("usuario");
        int armarios = contarRegistros("armarios");
        int reservas = contarRegistros("ordemreserva");

        System.out.println();
        System.out.println("===== ESTADO INICIAL DOS REGISTROS =====");
        System.out.println("Pessoas: " + pessoas);
        System.out.println("Clientes: " + clientes);
        System.out.println("Usuarios: " + usuarios);
        System.out.println("Armarios: " + armarios);
        System.out.println("Reservas: " + reservas);

        if (pessoas != 3
                || clientes != 2
                || usuarios != 1
                || armarios != 9
                || reservas != 11) {

            throw new IllegalStateException(
                    "Contagens iniciais diferentes das esperadas.");
        }

        validarRegistrosOriginais();

        System.out.println("Estado inicial dos registros validado.");
    }

    private static void validarRegistrosOriginais() throws ClassNotFoundException, SQLException {

        Usuario usuarioOriginal = dao.consultarUsuario(5);

        if (usuarioOriginal == null
                || usuarioOriginal.getId() != 5) {

            throw new IllegalStateException(
                    "Usuario original de ID 5 nao encontrado.");
        }

        String sql = "select "
                + "(select count(*) from ordemreserva "
                + "where usuario_id = ?) as reservas_usuario, "
                + "(select count(*) from pessoa "
                + "where nome like ?) as pessoas_temporarias, "
                + "(select count(*) from usuario "
                + "where left(login, 6) = ? "
                + "or (email like ? and email like ?)) "
                + "as usuarios_temporarios";

        try (Connection con = Conexao.getConexaoMySQL();
                PreparedStatement comando = con.prepareStatement(sql)) {

            comando.setInt(1, 5);
            comando.setString(2, "Usuario Teste Seguranca %");
            comando.setString(3, "teste_");
            comando.setString(4, "teste.%");
            comando.setString(5, "%@example.com");

            try (ResultSet rs = comando.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException(
                            "Nao foi possivel validar os registros originais.");
                }

                int reservasUsuario = rs.getInt("reservas_usuario");
                int pessoasTemporarias = rs.getInt("pessoas_temporarias");
                int usuariosTemporarios = rs.getInt("usuarios_temporarios");

                if (reservasUsuario != 11) {
                    throw new IllegalStateException(
                            "Relacionamentos do usuario original divergentes.");
                }

                if (pessoasTemporarias != 0
                        || usuariosTemporarios != 0) {

                    throw new IllegalStateException(
                            "Existem registros temporarios preexistentes.");
                }

                System.out.println("Usuario original de ID 5: encontrado");
                System.out.println("Reservas do usuario original: "
                        + reservasUsuario);
                System.out.println("Pessoas temporarias: "
                        + pessoasTemporarias);
                System.out.println("Usuarios temporarios: "
                        + usuariosTemporarios);
                System.out.println("Verificacoes complementares concluidas.");
            }
        }
    }

    private static Usuario criarUsuarioTeste(String senha) {

        String identificador = UUID.randomUUID().toString();

        Usuario usuario = new Usuario();

        usuario.setNome("Usuario Teste Seguranca " + identificador);
        usuario.setEmail("teste." + identificador + "@example.com");
        usuario.setLogin("teste_" + identificador);
        usuario.setSenha(senha);

        return usuario;
    }

    private static void registrar(String teste, boolean resultado) {

        if (resultado) {

            aprovados++;

            System.out.println("[APROVADO] " + teste);

        } else {

            reprovados++;

            System.out.println("[REPROVADO] " + teste);

            throw new IllegalStateException(
                    "Execucao interrompida apos a reprovacao: " + teste);
        }
    }

    private static String consultarCredencial(Usuario usuario) throws ClassNotFoundException, SQLException {

        validarIdentidadeUsuarioTeste(usuario);

        String sql = "select usuario.senha "
                + "from usuario "
                + "INNER JOIN pessoa on pessoa.id = usuario.id "
                + "where usuario.id = ? "
                + "and usuario.login = ? "
                + "and usuario.email = ? "
                + "and pessoa.nome = ?";

        try (Connection con = Conexao.getConexaoMySQL();
             PreparedStatement comando = con.prepareStatement(sql)) {

            comando.setInt(1, usuario.getId());
            comando.setString(2, usuario.getLogin());
            comando.setString(3, usuario.getEmail());
            comando.setString(4, usuario.getNome());

            try (ResultSet rs = comando.executeQuery()) {

                if (rs.next()) {

                    return rs.getString("senha");
                }
            }
        }

        throw new SQLException(
                "Credencial do usuario temporario nao encontrada.");
    }

    private static void validarIdentidadeUsuarioTeste(Usuario usuario) {

        if (usuario == null
                || usuario.getId() <= 0
                || usuario.getId() == 5
                || usuario.getNome() == null
                || !usuario.getNome().startsWith(
                        "Usuario Teste Seguranca ")
                || usuario.getLogin() == null
                || !usuario.getLogin().startsWith("teste_")
                || usuario.getEmail() == null
                || !usuario.getEmail().startsWith("teste.")
                || !usuario.getEmail().endsWith("@example.com")) {

            throw new IllegalArgumentException(
                    "Identidade de usuario temporario invalida.");
        }
    }

    private static int contarRegistros(String tabela) throws ClassNotFoundException, SQLException {

        if (!"pessoa".equals(tabela)
                && !"cliente".equals(tabela)
                && !"usuario".equals(tabela)
                && !"armarios".equals(tabela)
                && !"ordemreserva".equals(tabela)) {

            throw new IllegalArgumentException("Tabela invalida.");
        }

        String sql = "select count(*) from " + tabela;

        try (Connection con = Conexao.getConexaoMySQL();
             PreparedStatement comando = con.prepareStatement(sql);
             ResultSet rs = comando.executeQuery()) {

            if (rs.next()) {

                return rs.getInt(1);
            }
        }

        throw new SQLException(
                "Nao foi possivel contar os registros.");
    }

    private static int contarPessoasPorNome(String nome) throws ClassNotFoundException, SQLException {

        String sql = "select count(*) from pessoa "
                + "where nome = ?";

        try (Connection con = Conexao.getConexaoMySQL();
             PreparedStatement comando = con.prepareStatement(sql)) {

            comando.setString(1, nome);

            try (ResultSet rs = comando.executeQuery()) {

                if (rs.next()) {

                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException(
                "Nao foi possivel consultar a pessoa pelo nome.");
    }

    private static void excluirUsuarioTeste(Usuario usuario) throws ClassNotFoundException, SQLException {

        // Nenhum ID atribuido: nao realizar exclusao.

        if (usuario == null || usuario.getId() <= 0) {

            return;
        }

        validarIdentidadeUsuarioTeste(usuario);

        Usuario usuarioBanco = dao.consultarUsuario(
                usuario.getId());

        if (usuarioBanco == null) {

            return;
        }

        if (usuario.getId() != usuarioBanco.getId()
                || !usuario.getNome().equals(
                        usuarioBanco.getNome())
                || !usuario.getEmail().equals(
                        usuarioBanco.getEmail())
                || !usuario.getLogin().equals(
                        usuarioBanco.getLogin())) {

            throw new SQLException(
                    "Identidade do usuario temporario divergente.");
        }

        dao.excluir(usuarioBanco);
    }

    private static void limparUsuariosTeste(Usuario... usuarios) throws Exception {

        Exception erroLimpeza = null;

        for (Usuario usuario : usuarios) {

            if (usuario == null) {

                continue;
            }

            try {

                excluirUsuarioTeste(usuario);

            } catch (Exception ex) {

                if (erroLimpeza == null) {

                    erroLimpeza = ex;

                } else if (erroLimpeza != ex) {

                    erroLimpeza.addSuppressed(ex);
                }

            } catch (Error ex) {

                if (erroLimpeza != null) {

                    ex.addSuppressed(erroLimpeza);
                }

                throw ex;

            } finally {

                usuario.setSenha(null);
            }
        }

        if (erroLimpeza != null) {

            throw erroLimpeza;
        }
    }

    private static void testarCadastroValido() throws Exception {

        System.out.println();
        System.out.println("===== TESTES DE CADASTRO VALIDO =====");

        int pessoasAntes = contarRegistros("pessoa");
        int usuariosAntes = contarRegistros("usuario");

        String senhaOriginal = "SenhaTeste@2026";

        Usuario usuario = criarUsuarioTeste(senhaOriginal);

        String emailEsperado = usuario.getEmail();

        usuario.setEmail("  "
                + emailEsperado.toUpperCase(Locale.ROOT)
                + "  ");

        Throwable erroOriginal = null;

        try {

            // Verificar se o nome temporario ainda nao existe.

            if (contarPessoasPorNome(usuario.getNome()) != 0) {

                throw new IllegalStateException(
                        "Nome temporario ja existente.");
            }

            dao.cadastrar(usuario);

            Usuario usuarioBanco = dao.consultarUsuario(
                    usuario.getId());

            // CAD-01 - Cadastro valido

            boolean cadastroValido =
                    usuario.getId() > 0
                    && usuarioBanco != null
                    && usuarioBanco.getId() == usuario.getId()
                    && usuario.getNome().equals(
                            usuarioBanco.getNome())
                    && usuario.getLogin().equals(
                            usuarioBanco.getLogin())
                    && contarRegistros("pessoa") == pessoasAntes + 1
                    && contarRegistros("usuario") == usuariosAntes + 1
                    && contarPessoasPorNome(usuario.getNome()) == 1;

            registrar("CAD-01 - Cadastro valido", cadastroValido);

            // CAD-02 - Protecao da senha

            String credencial = consultarCredencial(usuario);

            boolean senhaProtegida =
                    credencial != null
                    && !senhaOriginal.equals(credencial)
                    && credencial.startsWith(
                            "pbkdf2-sha256$600000$")
                    && credencial.length() == 90
                    && SenhaUtil.verificarSenha(
                            senhaOriginal, credencial)
                    && !SenhaUtil.verificarSenha(
                            "SenhaIncorreta@2026", credencial);

            registrar("CAD-02 - Protecao da senha", senhaProtegida);

            // CAD-03 - Normalizacao do e-mail

            boolean emailNormalizado =
                    usuarioBanco != null
                    && emailEsperado.equals(usuarioBanco.getEmail())
                    && emailEsperado.equals(usuario.getEmail());

            registrar("CAD-03 - Normalizacao do e-mail",
                    emailNormalizado);

            // CAD-10 - Limpeza da senha do objeto

            registrar("CAD-10 - Senha removida do objeto",
                    usuario.getSenha() == null);

        } catch (Exception | Error ex) {

            erroOriginal = ex;

            throw ex;

        } finally {

            try {

                limparUsuariosTeste(usuario);

                boolean limpezaRealizada =
                        contarRegistros("pessoa") == pessoasAntes
                        && contarRegistros("usuario") == usuariosAntes
                        && contarPessoasPorNome(usuario.getNome()) == 0;

                if (!limpezaRealizada) {

                    throw new IllegalStateException(
                            "Divergencia apos a limpeza do cadastro valido.");
                }

                System.out.println(
                        "Contagens iniciais restauradas.");

            } catch (Exception | Error ex) {

                if (erroOriginal != null) {

                    if (erroOriginal != ex) {

                        erroOriginal.addSuppressed(ex);
                    }

                } else {

                    throw ex;
                }
            }
        }
    }

    private static void testarCadastroSenhaInvalida(String teste, String senha, String mensagemEsperada) throws Exception {

        int pessoasAntes = contarRegistros("pessoa");
        int usuariosAntes = contarRegistros("usuario");

        Usuario usuario = criarUsuarioTeste(senha);

        boolean recusaCorreta = false;

        Throwable erroOriginal = null;

        try {

            // Verificar a inexistencia inicial do nome temporario.

            if (contarPessoasPorNome(usuario.getNome()) != 0) {

                throw new IllegalStateException(
                        "Nome temporario ja existente.");
            }

            // Tentar realizar o cadastro com a senha invalida.

            try {

                dao.cadastrar(usuario);

            } catch (SQLException ex) {

                recusaCorreta =
                        mensagemEsperada.equals(ex.getMessage())
                        && ex.getCause() instanceof IllegalArgumentException
                        && ex.getSuppressed().length == 0
                        && ex.getCause().getSuppressed().length == 0;

                // Interromper diante de uma falha inesperada.

                if (!recusaCorreta) {

                    throw ex;
                }
            }

            // Verificar a preservacao dos registros.

            boolean registrosPreservados =
                    contarRegistros("pessoa") == pessoasAntes
                    && contarRegistros("usuario") == usuariosAntes;

            // Verificar a ausencia de registros residuais.

            boolean semRegistroResidual =
                    contarPessoasPorNome(usuario.getNome()) == 0;

            // Nenhum ID deve ser atribuido ao objeto.

            boolean idNaoGerado = usuario.getId() == 0;

            // Registrar o resultado do cenario.

            registrar(teste,
                    recusaCorreta
                    && registrosPreservados
                    && semRegistroResidual
                    && idNaoGerado);

        } catch (Exception | Error ex) {

            erroOriginal = ex;

            throw ex;

        } finally {

            try {

                limparUsuariosTeste(usuario);

                boolean limpezaRealizada =
                        contarRegistros("pessoa") == pessoasAntes
                        && contarRegistros("usuario") == usuariosAntes
                        && contarPessoasPorNome(usuario.getNome()) == 0;

                if (!limpezaRealizada) {

                    throw new IllegalStateException(
                            "Divergencia apos a limpeza do teste de senha invalida.");
                }

            } catch (Exception | Error ex) {

                if (erroOriginal != null) {

                    if (erroOriginal != ex) {

                        erroOriginal.addSuppressed(ex);
                    }

                } else {

                    throw ex;
                }
            }
        }
    }

    private static void testarSenhasInvalidas() throws Exception {

        System.out.println();
        System.out.println("===== TESTES DE SENHAS INVALIDAS =====");

        // CAD-04 - Senha nula

        testarCadastroSenhaInvalida(
                "CAD-04 - Senha nula",
                null,
                "A senha deve ser informada.");

        // CAD-05 - Senha vazia

        testarCadastroSenhaInvalida(
                "CAD-05 - Senha vazia",
                "",
                "A senha deve possuir entre 8 e 128 caracteres.");

        // CAD-06 - Senha inferior a 8 caracteres

        testarCadastroSenhaInvalida(
                "CAD-06 - Senha inferior a 8 caracteres",
                "1234567",
                "A senha deve possuir entre 8 e 128 caracteres.");

        // CAD-07 - Senha superior a 128 caracteres

        testarCadastroSenhaInvalida(
                "CAD-07 - Senha superior a 128 caracteres",
                "a".repeat(129),
                "A senha deve possuir entre 8 e 128 caracteres.");
    }

    private static void testarCadastroDuplicado(String teste, boolean duplicarEmail) throws Exception {

        int pessoasAntes = contarRegistros("pessoa");
        int usuariosAntes = contarRegistros("usuario");

        Usuario usuarioReferencia =
                criarUsuarioTeste("SenhaReferencia@2026");

        Usuario usuarioDuplicado =
                criarUsuarioTeste("SenhaDuplicada@2026");

        Throwable erroOriginal = null;

        try {

            // Verificar a independencia dos usuarios temporarios.

            if (usuarioReferencia.getNome().equals(
                        usuarioDuplicado.getNome())
                    || usuarioReferencia.getEmail().equals(
                        usuarioDuplicado.getEmail())
                    || usuarioReferencia.getLogin().equals(
                        usuarioDuplicado.getLogin())
                    || contarPessoasPorNome(
                        usuarioReferencia.getNome()) != 0
                    || contarPessoasPorNome(
                        usuarioDuplicado.getNome()) != 0) {

                throw new IllegalStateException(
                        "Identificadores temporarios invalidos.");
            }

            // Cadastrar o usuario de referencia.

            dao.cadastrar(usuarioReferencia);

            int pessoasReferencia = contarRegistros("pessoa");
            int usuariosReferencia = contarRegistros("usuario");

            Usuario referenciaAntes = dao.consultarUsuario(
                    usuarioReferencia.getId());

            // Verificar a preparacao do cenario.

            if (usuarioReferencia.getId() <= 0
                    || referenciaAntes == null
                    || referenciaAntes.getId()
                        != usuarioReferencia.getId()
                    || !usuarioReferencia.getNome().equals(
                        referenciaAntes.getNome())
                    || !usuarioReferencia.getEmail().equals(
                        referenciaAntes.getEmail())
                    || !usuarioReferencia.getLogin().equals(
                        referenciaAntes.getLogin())
                    || pessoasReferencia != pessoasAntes + 1
                    || usuariosReferencia != usuariosAntes + 1
                    || contarPessoasPorNome(
                        usuarioReferencia.getNome()) != 1
                    || contarPessoasPorNome(
                        usuarioDuplicado.getNome()) != 0) {

                throw new IllegalStateException(
                        "Falha na preparacao do teste de duplicidade.");
            }

            // Consultar a credencial original da referencia.

            String credencialAntes =
                    consultarCredencial(usuarioReferencia);

            if (credencialAntes == null
                    || !credencialAntes.startsWith(
                        "pbkdf2-sha256$600000$")
                    || credencialAntes.length() != 90
                    || !SenhaUtil.verificarSenha(
                        "SenhaReferencia@2026", credencialAntes)) {

                throw new IllegalStateException(
                        "Credencial de referencia invalida.");
            }

            // Provocar exclusivamente a duplicidade desejada.

            if (duplicarEmail) {

                usuarioDuplicado.setEmail(
                        usuarioReferencia.getEmail());

            } else {

                usuarioDuplicado.setLogin(
                        usuarioReferencia.getLogin());
            }

            boolean recusaCorreta = false;

            // Tentar cadastrar o usuario duplicado.

            try {

                dao.cadastrar(usuarioDuplicado);

            } catch (SQLException ex) {

                recusaCorreta =
                        "23000".equals(ex.getSQLState())
                        && ex.getErrorCode() == 1062
                        && ex.getSuppressed().length == 0;

                if (!recusaCorreta) {

                    throw ex;
                }
            }

            // Verificar a preservacao das contagens.

            boolean registrosPreservados =
                    contarRegistros("pessoa") == pessoasReferencia
                    && contarRegistros("usuario") == usuariosReferencia;

            // Verificar a ausencia de registro residual.

            boolean semRegistroOrfao =
                    contarPessoasPorNome(
                        usuarioDuplicado.getNome()) == 0;

            // Verificar se nenhum ID foi atribuido.

            boolean idNaoGerado =
                    usuarioDuplicado.getId() == 0;

            // Verificar a preservacao do usuario de referencia.

            Usuario referenciaBanco = dao.consultarUsuario(
                    usuarioReferencia.getId());

            boolean referenciaPreservada =
                    referenciaBanco != null
                    && referenciaBanco.getId()
                        == referenciaAntes.getId()
                    && referenciaAntes.getNome().equals(
                        referenciaBanco.getNome())
                    && referenciaAntes.getEmail().equals(
                        referenciaBanco.getEmail())
                    && referenciaAntes.getLogin().equals(
                        referenciaBanco.getLogin())
                    && contarPessoasPorNome(
                        usuarioReferencia.getNome()) == 1;

            // Verificar a preservacao da credencial.

            boolean credencialPreservada = false;

            if (referenciaPreservada) {

                String credencialDepois =
                        consultarCredencial(usuarioReferencia);

                credencialPreservada =
                        credencialAntes.equals(credencialDepois);
            }

            // Registrar o resultado do cenario.

            registrar(teste,
                    recusaCorreta
                    && registrosPreservados
                    && semRegistroOrfao
                    && idNaoGerado
                    && referenciaPreservada
                    && credencialPreservada);

        } catch (Exception | Error ex) {

            erroOriginal = ex;

            throw ex;

        } finally {

            try {

                limparUsuariosTeste(
                        usuarioDuplicado,
                        usuarioReferencia);

                boolean limpezaRealizada =
                        contarRegistros("pessoa") == pessoasAntes
                        && contarRegistros("usuario") == usuariosAntes
                        && contarPessoasPorNome(
                            usuarioReferencia.getNome()) == 0
                        && contarPessoasPorNome(
                            usuarioDuplicado.getNome()) == 0;

                if (!limpezaRealizada) {

                    throw new IllegalStateException(
                            "Divergencia apos a limpeza do teste de duplicidade.");
                }

                System.out.println(
                        "Contagens iniciais restauradas.");

            } catch (Exception | Error ex) {

                if (erroOriginal != null) {

                    if (erroOriginal != ex) {

                        erroOriginal.addSuppressed(ex);
                    }

                } else {

                    throw ex;
                }
            }
        }
    }

    private static void exibirResumo(boolean execucaoConcluida) {

        int totalRegistrados = aprovados + reprovados;

        System.out.println();

        System.out.println("===== RESULTADO DOS TESTES =====");

        System.out.println(
                "Total esperado: " + TOTAL_TESTES_ESPERADOS);

        System.out.println(
                "Total registrado: " + totalRegistrados);

        System.out.println("Aprovados: " + aprovados);

        System.out.println("Reprovados: " + reprovados);

        System.out.println(
                "Fluxo concluido: "
                + (execucaoConcluida ? "SIM" : "NAO"));

        if (!execucaoAutorizada) {

            System.out.println(
                    "RESULTADO: NAO AUTORIZADO");

        } else if (reprovados > 0) {

            System.out.println(
                    "RESULTADO: REPROVADO");

        } else if (!execucaoConcluida) {

            System.out.println(
                    "RESULTADO: INTERROMPIDO");

        } else if (aprovados == TOTAL_TESTES_ESPERADOS
                && reprovados == 0) {

            System.out.println(
                    "RESULTADO: APROVADO");

        } else {

            System.out.println(
                    "RESULTADO: INCONSISTENTE");
        }
    }

    private static void testarDuplicidades() throws Exception {

        System.out.println();
        System.out.println("===== TESTES DE DUPLICIDADE =====");

        // CAD-08 - E-mail duplicado

        testarCadastroDuplicado(
                "CAD-08 - E-mail duplicado e rollback",
                true);

        // CAD-09 - Login duplicado

        testarCadastroDuplicado(
                "CAD-09 - Login duplicado e rollback",
                false);
    }

    private static void testarConsultas() throws Exception {

        System.out.println();
        System.out.println("===== TESTES DE CONSULTA DE USUARIOS =====");

        int idUsuarioOriginal = 5;

        Usuario usuario = dao.consultarUsuario(idUsuarioOriginal);

        // CON-01 - Consulta de usuario existente

        String sql = "select p.id, p.nome, u.email, u.login, "
                    + "case when u.senha is not null "
                    + "and binary left(u.senha, "
                    + "char_length('pbkdf2-sha256$600000$')) "
                    + "= binary 'pbkdf2-sha256$600000$' "
                    + "and char_length(u.senha) = 90 "
                    + "then 1 else 0 end as credencial_protegida "
                    + "from pessoa p "
                    + "inner join usuario u on p.id = u.id "
                    + "where p.id = ?";

        boolean dadosCorretos = false;
        boolean credencialProtegida = false;

        try (Connection con = Conexao.getConexaoMySQL();
                PreparedStatement comando = con.prepareStatement(sql)) {

            comando.setInt(1, idUsuarioOriginal);

            try (ResultSet rs = comando.executeQuery()) {

                if (rs.next()) {

                    dadosCorretos = usuario != null
                            && usuario.getId() == rs.getInt("id")
                            && Objects.equals(
                                    usuario.getNome(),
                                    rs.getString("nome"))
                            && Objects.equals(
                                    usuario.getEmail(),
                                    rs.getString("email"))
                            && Objects.equals(
                                    usuario.getLogin(),
                                    rs.getString("login"));

                    credencialProtegida =
                                    rs.getInt("credencial_protegida") == 1;
                }
            }
        }

        registrar(
                "CON-01 - Consulta de usuario existente",
                dadosCorretos);

        // CON-02 - Protecao da credencial na consulta

        registrar(
                "CON-02 - Senha nao retornada na consulta",
                usuario != null && usuario.getSenha() == null);

        // CON-03 - Consulta de usuario inexistente

        Usuario usuarioInexistente = dao.consultarUsuario(-1);

        registrar(
                "CON-03 - Consulta de usuario inexistente",
                usuarioInexistente == null);

        // CON-04 - Protecao da credencial original

        registrar(
                "CON-04 - Credencial protegida nao exposta",
                credencialProtegida
                        && usuario != null
                        && usuario.getSenha() == null);

        // CON-05 - Preservacao das associacoes com reservas

        OrdemReservaDAO ordemDAO = new OrdemReservaDAO();

        List<OrdemReserva> reservas = ordemDAO.consultarTodos();

        boolean associacoesPreservadas =
                reservas != null && reservas.size() == 11;

        if (associacoesPreservadas) {

            for (OrdemReserva reserva : reservas) {

                if (reserva == null) {

                    associacoesPreservadas = false;

                    break;
                }

                Usuario responsavel = reserva.getUsuario();

                if (responsavel == null
                        || responsavel.getId() != idUsuarioOriginal
                        || !Objects.equals(
                                responsavel.getNome(),
                                usuario.getNome())
                        || !Objects.equals(
                                responsavel.getEmail(),
                                usuario.getEmail())
                        || !Objects.equals(
                                responsavel.getLogin(),
                                usuario.getLogin())
                        || responsavel.getSenha() != null) {

                    associacoesPreservadas = false;

                    break;
                }
            }
        }

        registrar(
                "CON-05 - Associacoes com reservas preservadas",
                associacoesPreservadas);
    }

    private static void testarAtualizacaoSemNovaSenha() throws Exception {

        Usuario usuario = criarUsuarioTeste("SenhaTeste@123");

        Throwable erroOriginal = null;

        try {

            dao.cadastrar(usuario);

            String hashOriginal = consultarCredencial(usuario);

            // ATU-01 - Senha nula

            usuario.setSenha(null);

            dao.atualizar(usuario);

            registrar(
                    "ATU-01 - Senha nula preserva o hash",
                    Objects.equals(
                            hashOriginal,
                            consultarCredencial(usuario))
                    && dadosUsuarioIguais(
                            usuario,
                            dao.consultarUsuario(usuario.getId())));

            // ATU-02 - Senha vazia

            usuario.setSenha("");

            dao.atualizar(usuario);

            registrar(
                    "ATU-02 - Senha vazia preserva o hash",
                    Objects.equals(
                            hashOriginal,
                            consultarCredencial(usuario))
                    && dadosUsuarioIguais(
                            usuario,
                            dao.consultarUsuario(usuario.getId())));

            // ATU-10 - Atualizacao com dados identicos

            Usuario dadosIdenticos = copiarUsuario(usuario);

            dao.atualizar(dadosIdenticos);

            registrar(
                    "ATU-10 - Atualizacao com dados identicos",
                    dadosUsuarioIguais(
                            usuario,
                            dao.consultarUsuario(usuario.getId()))
                    && Objects.equals(
                            hashOriginal,
                            consultarCredencial(usuario)));

        } catch (Exception | Error ex) {

            erroOriginal = ex;
            throw ex;

        } finally {

            try {

                limparUsuariosTeste(usuario);

            } catch (Exception | Error ex) {

                if (erroOriginal != null) {

                    if (erroOriginal != ex) {
                        erroOriginal.addSuppressed(ex);
                    }

                } else {

                    throw ex;
                }
            }
        }
    }

    private static void testarAlteracaoDeSenha() throws Exception {

        String senhaOriginal = "SenhaOriginal@123";
        String novaSenha = "NovaSenha@456";
        String senhaComEspacos = " SenhaComEspacos@789 ";

        Usuario usuario = criarUsuarioTeste(senhaOriginal);

        Throwable erroOriginal = null;

        try {

            dao.cadastrar(usuario);

            String hashOriginal = consultarCredencial(usuario);

            usuario.setSenha(novaSenha);

            dao.atualizar(usuario);

            String novoHash = consultarCredencial(usuario);

            // ATU-03 - Geracao de novo hash

            registrar(
                    "ATU-03 - Nova senha protegida",
                    novoHash != null
                    && novoHash.startsWith("pbkdf2-sha256$")
                    && novoHash.length() == 90
                    && !Objects.equals(hashOriginal, novoHash)
                    && !Objects.equals(novaSenha, novoHash));

            // ATU-04 - Senha antiga rejeitada

            registrar(
                    "ATU-04 - Senha antiga rejeitada",
                    !SenhaUtil.verificarSenha(
                            senhaOriginal, novoHash));

            // ATU-05 - Nova senha aceita

            registrar(
                    "ATU-05 - Nova senha aceita",
                    SenhaUtil.verificarSenha(
                            novaSenha, novoHash));

            // ATU-11 - Senha removida do objeto

            registrar(
                    "ATU-11 - Senha removida apos atualizacao",
                    usuario.getSenha() == null
                    && dadosUsuarioIguais(
                            usuario,
                            dao.consultarUsuario(usuario.getId())));

            // ATU-12 - Preservacao dos espacos

            usuario.setSenha(senhaComEspacos);

            dao.atualizar(usuario);

            String hashComEspacos = consultarCredencial(usuario);

            registrar(
                    "ATU-12 - Espacos da senha preservados",
                    SenhaUtil.verificarSenha(
                            senhaComEspacos, hashComEspacos)
                    && !SenhaUtil.verificarSenha(
                            senhaComEspacos.trim(), hashComEspacos)
                    && !SenhaUtil.verificarSenha(
                            novaSenha, hashComEspacos)
                    && usuario.getSenha() == null);

        } catch (Exception | Error ex) {

            erroOriginal = ex;
            throw ex;

        } finally {

            try {

                limparUsuariosTeste(usuario);

            } catch (Exception | Error ex) {

                if (erroOriginal != null) {

                    if (erroOriginal != ex) {
                        erroOriginal.addSuppressed(ex);
                    }

                } else {

                    throw ex;
                }
            }
        }
    }

    private static void testarAtualizacaoSenhaInvalida() throws Exception {

        Usuario usuario = criarUsuarioTeste("SenhaTeste@123");

        Throwable erroOriginal = null;

        try {

            dao.cadastrar(usuario);

            String hashOriginal = consultarCredencial(usuario);

            Usuario alteracao = copiarUsuario(usuario);

            alteracao.setNome(
                    usuario.getNome() + " Alterado");

            alteracao.setSenha("1234567");

            boolean recusado = false;

            try {

                dao.atualizar(alteracao);

            } catch (SQLException ex) {

                if (!"A senha deve possuir entre 8 e 128 caracteres."
                        .equals(ex.getMessage())
                        || !(ex.getCause()
                                instanceof IllegalArgumentException)
                        || ex.getSuppressed().length != 0
                        || ex.getCause().getSuppressed().length != 0) {

                    throw ex;
                }

                recusado = true;
            }

            registrar(
                    "ATU-06 - Senha invalida e dados preservados",
                    recusado
                    && dadosUsuarioIguais(
                            usuario,
                            dao.consultarUsuario(usuario.getId()))
                    && Objects.equals(
                            hashOriginal,
                            consultarCredencial(usuario))
                    && contarPessoasPorNome(
                            alteracao.getNome()) == 0);

        } catch (Exception | Error ex) {

            erroOriginal = ex;
            throw ex;

        } finally {

            try {

                limparUsuariosTeste(usuario);

            } catch (Exception | Error ex) {

                if (erroOriginal != null) {

                    if (erroOriginal != ex) {
                        erroOriginal.addSuppressed(ex);
                    }

                } else {

                    throw ex;
                }
            }
        }
    }

    private static void testarAtualizacaoDuplicada(String teste, boolean duplicarEmail) throws Exception {

        Usuario referencia = criarUsuarioTeste("SenhaRef@123");
        Usuario usuario = criarUsuarioTeste("SenhaTeste@456");

        Throwable erroOriginal = null;

        try {

            dao.cadastrar(referencia);
            dao.cadastrar(usuario);

            String hashReferencia =
                    consultarCredencial(referencia);

            String hashOriginal =
                    consultarCredencial(usuario);

            Usuario alteracao = copiarUsuario(usuario);

            alteracao.setNome(
                    usuario.getNome() + " Alterado");

            alteracao.setSenha("NovaSenha@789");

            if (duplicarEmail) {

                alteracao.setEmail(referencia.getEmail());

            } else {

                alteracao.setLogin(referencia.getLogin());
            }

            boolean recusado = false;

            try {

                dao.atualizar(alteracao);

            } catch (SQLException ex) {

                if (!"23000".equals(ex.getSQLState())
                        || ex.getErrorCode() != 1062
                        || ex.getSuppressed().length != 0) {

                    throw ex;
                }

                recusado = true;
            }

            registrar(
                    teste,
                    recusado
                    && dadosUsuarioIguais(
                            usuario,
                            dao.consultarUsuario(usuario.getId()))
                    && dadosUsuarioIguais(
                            referencia,
                            dao.consultarUsuario(referencia.getId()))
                    && Objects.equals(
                            hashOriginal,
                            consultarCredencial(usuario))
                    && Objects.equals(
                            hashReferencia,
                            consultarCredencial(referencia))
                    && contarPessoasPorNome(
                            alteracao.getNome()) == 0);

        } catch (Exception | Error ex) {

            erroOriginal = ex;
            throw ex;

        } finally {

            try {

                limparUsuariosTeste(usuario, referencia);

            } catch (Exception | Error ex) {

                if (erroOriginal != null) {

                    if (erroOriginal != ex) {
                        erroOriginal.addSuppressed(ex);
                    }

                } else {

                    throw ex;
                }
            }
        }
    }

    private static void testarAtualizacaoInexistente() throws Exception {

        Usuario usuario = criarUsuarioTeste("SenhaTeste@123");

        usuario.setId(-1);

        String sql = "select count(*) from pessoa where id = ?";

        try (Connection con = Conexao.getConexaoMySQL();
                PreparedStatement comando =
                        con.prepareStatement(sql)) {

            comando.setInt(1, usuario.getId());

            try (ResultSet rs = comando.executeQuery()) {

                if (!rs.next() || rs.getInt(1) != 0) {

                    throw new IllegalStateException(
                            "ID escolhido para o teste nao esta livre.");
                }
            }
        }

        int pessoasAntes = contarRegistros("pessoa");
        int usuariosAntes = contarRegistros("usuario");

        boolean recusado = false;

        try {

            dao.atualizar(usuario);

        } catch (SQLException ex) {

        if (!"Pessoa não encontrada.".equals(ex.getMessage())
                || ex.getSQLState() != null
                || ex.getErrorCode() != 0
                || ex.getCause() != null
                || ex.getSuppressed().length != 0) {

            throw ex;
        }

        recusado = true;

        } finally {

            usuario.setSenha(null);
        }

        registrar(
                "ATU-09 - Atualizacao de usuario inexistente",
                recusado
                && dao.consultarUsuario(usuario.getId()) == null
                && contarRegistros("pessoa") == pessoasAntes
                && contarRegistros("usuario") == usuariosAntes
                && contarPessoasPorNome(usuario.getNome()) == 0);
    }

    private static void testarAtualizacoes() throws Exception {

        System.out.println();
        System.out.println(
                "===== TESTES DE ATUALIZACAO PROTEGIDA =====");

        testarAtualizacaoSemNovaSenha();

        testarAlteracaoDeSenha();

        testarAtualizacaoSenhaInvalida();

        testarAtualizacaoDuplicada(
                "ATU-07 - E-mail duplicado e rollback",
                true);

        testarAtualizacaoDuplicada(
                "ATU-08 - Login duplicado e rollback",
                false);

        testarAtualizacaoInexistente();

        validarEstadoInicial();
    }

    private static boolean dadosClienteIguais(Cliente esperado, Cliente encontrado) {

        return esperado != null
                && encontrado != null
                && esperado.getId() == encontrado.getId()
                && Objects.equals(
                        esperado.getNome(),
                        encontrado.getNome())
                && Objects.equals(
                        esperado.getCurso(),
                        encontrado.getCurso())
                && Objects.equals(
                        esperado.getTelefone(),
                        encontrado.getTelefone());
    }

    private static boolean pessoaExiste(int id) throws Exception {

        String sql = "select count(*) from pessoa where id = ?";

        try (Connection con = Conexao.getConexaoMySQL();
                PreparedStatement comando =
                        con.prepareStatement(sql)) {

            comando.setInt(1, id);

            try (ResultSet rs = comando.executeQuery()) {

                if (rs.next()) {

                    return rs.getInt(1) > 0;
                }
            }
        }

        throw new SQLException(
                "Nao foi possivel verificar a existencia da pessoa.");
    }

    private static void limparClienteTeste(Cliente cliente) throws Exception {

        if (cliente == null || cliente.getId() <= 0) {

            return;
        }

        if (cliente.getId() == 4
                || cliente.getId() == 5
                || cliente.getId() == 6
                || cliente.getNome() == null
                || !cliente.getNome().startsWith(
                        "Cliente Teste Regressao ")) {

            throw new IllegalArgumentException(
                    "Cliente temporario invalido para exclusao.");
        }

        Cliente encontrado =
                dao.consultarCliente(cliente.getId());

        if (encontrado == null) {

            if (pessoaExiste(cliente.getId())) {

                throw new IllegalStateException(
                        "Registro residual na tabela pessoa.");
            }

            return;
        }

        if (!dadosClienteIguais(cliente, encontrado)) {

            throw new IllegalStateException(
                    "Identidade do cliente temporario divergente.");
        }

        dao.excluir(cliente);

        if (dao.consultarCliente(cliente.getId()) != null
                || pessoaExiste(cliente.getId())) {

            throw new IllegalStateException(
                    "Cliente temporario nao removido integralmente.");
        }
    }

    private static void testarOperacoesCliente() throws Exception {

        int pessoasAntes = contarRegistros("pessoa");
        int clientesAntes = contarRegistros("cliente");

        Cliente cliente = new Cliente();

        cliente.setNome(
                "Cliente Teste Regressao "
                + UUID.randomUUID().toString());

        cliente.setCurso("Curso de Teste");
        cliente.setTelefone("00000000000");

        Cliente referenciaLimpeza = cliente;

        Throwable erroOriginal = null;

        try {

            // REG-01 - Cadastro de cliente

            dao.cadastrar(cliente);

            registrar(
                    "REG-01 - Cadastro de cliente",
                    cliente.getId() > 0
                    && pessoaExiste(cliente.getId())
                    && contarRegistros("pessoa")
                            == pessoasAntes + 1
                    && contarRegistros("cliente")
                            == clientesAntes + 1
                    && contarPessoasPorNome(
                            cliente.getNome()) == 1);

            // REG-02 - Consulta de cliente

            Cliente encontrado =
                    dao.consultarCliente(cliente.getId());

            registrar(
                    "REG-02 - Consulta de cliente",
                    dadosClienteIguais(cliente, encontrado));

            // REG-03 - Atualizacao de cliente

            Cliente alteracao = new Cliente();

            alteracao.setId(cliente.getId());
            alteracao.setNome(
                    cliente.getNome() + " Alterado");
            alteracao.setCurso("Curso Atualizado");
            alteracao.setTelefone("11111111111");

            dao.atualizar(alteracao);

            referenciaLimpeza = alteracao;

            registrar(
                    "REG-03 - Atualizacao de cliente",
                    dadosClienteIguais(
                            alteracao,
                            dao.consultarCliente(cliente.getId()))
                    && contarPessoasPorNome(
                            cliente.getNome()) == 0
                    && contarPessoasPorNome(
                            alteracao.getNome()) == 1
                    && contarRegistros("pessoa")
                            == pessoasAntes + 1
                    && contarRegistros("cliente")
                            == clientesAntes + 1);

            // REG-04 - Exclusao de cliente

            limparClienteTeste(referenciaLimpeza);

            registrar(
                    "REG-04 - Exclusao de cliente",
                    dao.consultarCliente(cliente.getId()) == null
                    && !pessoaExiste(cliente.getId())
                    && contarRegistros("pessoa") == pessoasAntes
                    && contarRegistros("cliente") == clientesAntes
                    && contarPessoasPorNome(
                            alteracao.getNome()) == 0);

        } catch (Exception | Error ex) {

            erroOriginal = ex;
            throw ex;

        } finally {

            try {

                limparClienteTeste(referenciaLimpeza);

            } catch (Exception | Error ex) {

                if (erroOriginal != null) {

                    if (erroOriginal != ex) {

                        erroOriginal.addSuppressed(ex);
                    }

                } else {

                    throw ex;
                }
            }
        }
    }

    private static void testarExclusaoUsuario() throws Exception {

        int pessoasAntes = contarRegistros("pessoa");
        int usuariosAntes = contarRegistros("usuario");

        Usuario usuario =
                criarUsuarioTeste("SenhaRegressao@123");

        Throwable erroOriginal = null;

        try {

            dao.cadastrar(usuario);

            if (usuario.getId() <= 0
                    || !pessoaExiste(usuario.getId())
                    || !dadosUsuarioIguais(
                            usuario,
                            dao.consultarUsuario(usuario.getId()))
                    || contarRegistros("pessoa")
                            != pessoasAntes + 1
                    || contarRegistros("usuario")
                            != usuariosAntes + 1) {

                throw new IllegalStateException(
                        "Cadastro preparatorio do usuario invalido.");
            }

            limparUsuariosTeste(usuario);

            registrar(
                    "REG-05 - Exclusao de usuario",
                    dao.consultarUsuario(usuario.getId()) == null
                    && !pessoaExiste(usuario.getId())
                    && contarRegistros("pessoa") == pessoasAntes
                    && contarRegistros("usuario") == usuariosAntes
                    && contarPessoasPorNome(
                            usuario.getNome()) == 0);

        } catch (Exception | Error ex) {

            erroOriginal = ex;
            throw ex;

        } finally {

            try {

                limparUsuariosTeste(usuario);

            } catch (Exception | Error ex) {

                if (erroOriginal != null) {

                    if (erroOriginal != ex) {

                        erroOriginal.addSuppressed(ex);
                    }

                } else {

                    throw ex;
                }
            }
        }
    }

    private static boolean dadosReservaIguais(OrdemReserva reserva, ResultSet rs) throws SQLException {

        if (reserva == null
                || reserva.getCliente() == null
                || reserva.getUsuario() == null
                || reserva.getArmario() == null
                || reserva.getStatus() == null) {

            return false;
        }

        java.sql.Date dataDevolucao =
                rs.getDate("data_devolucao");

        return reserva.getId() == rs.getInt("id")
                && reserva.getCliente().getId()
                        == rs.getInt("cliente_id")
                && reserva.getUsuario().getId()
                        == rs.getInt("usuario_id")
                && reserva.getArmario().getId()
                        == rs.getInt("armario_id")
                && reserva.getStatus().name().equals(
                        rs.getString("status"))
                && Objects.equals(
                        reserva.getDataInicio(),
                        rs.getDate("data_inicio").toLocalDate())
                && Objects.equals(
                        reserva.getDataFim(),
                        rs.getDate("data_fim").toLocalDate())
                && Objects.equals(
                        reserva.getDataDevolucao(),
                        dataDevolucao == null
                                ? null
                                : dataDevolucao.toLocalDate())
                && reserva.getUsuario().getSenha() == null;
    }

    private static void testarConsultasReservas() throws Exception {

        OrdemReservaDAO ordemDAO = new OrdemReservaDAO();

        // REG-06 - Consulta individual de reserva

        OrdemReserva consulta = new OrdemReserva();

        consulta.setId(8);

        OrdemReserva encontrada =
                ordemDAO.consultarById(consulta);

        boolean consultaCorreta = false;

        String sqlIndividual =
                "select * from ordemreserva where id = ?";

        try (Connection con = Conexao.getConexaoMySQL();
                PreparedStatement comando =
                        con.prepareStatement(sqlIndividual)) {

            comando.setInt(1, consulta.getId());

            try (ResultSet rs = comando.executeQuery()) {

                if (rs.next()) {

                    consultaCorreta =
                            dadosReservaIguais(encontrada, rs);
                }
            }
        }

        registrar(
                "REG-06 - Consulta individual de reserva",
                consultaCorreta);

        // REG-07 - Listagem de reservas

        List<OrdemReserva> reservas =
                ordemDAO.consultarTodos();

        Set<Integer> idsEncontrados = new HashSet<>();
        Set<Integer> idsEsperados = new HashSet<>();

        boolean listaCorreta =
                reservas != null
                && reservas.size() == 11;

        String sqlLista = "select * from ordemreserva";

        try (Connection con = Conexao.getConexaoMySQL();
                PreparedStatement comando =
                        con.prepareStatement(sqlLista);
                ResultSet rs = comando.executeQuery()) {

            while (rs.next()) {

                idsEsperados.add(rs.getInt("id"));

                if (!listaCorreta) {

                    continue;
                }

                OrdemReserva correspondente = null;

                for (OrdemReserva reserva : reservas) {

                    if (reserva != null
                            && reserva.getId()
                                    == rs.getInt("id")) {

                        correspondente = reserva;

                        break;
                    }
                }

                if (!dadosReservaIguais(correspondente, rs)) {

                    listaCorreta = false;
                }
            }
        }

        if (listaCorreta) {

            for (OrdemReserva reserva : reservas) {

                if (reserva == null
                        || !idsEncontrados.add(reserva.getId())) {

                    listaCorreta = false;

                    break;
                }
            }
        }

        registrar(
                "REG-07 - Listagem integral de reservas",
                listaCorreta
                && idsEsperados.size() == 11
                && idsEncontrados.equals(idsEsperados));
    }

    private static void testarPreservacaoRegistros() throws Exception {

        validarEstadoInicial();

        String[] tabelas = {
            "pessoa",
            "cliente",
            "usuario",
            "armarios",
            "ordemreserva"
        };

        String[] comparacoes = {
            "BINARY o.nome <=> BINARY r.nome",

            "(BINARY o.curso <=> BINARY r.curso) "
            + "and (BINARY o.telefone <=> BINARY r.telefone)",

            "(BINARY o.email <=> BINARY r.email) "
            + "and (BINARY o.login <=> BINARY r.login) "
            + "and (BINARY o.senha <=> BINARY r.senha)",

            "(BINARY o.codigo <=> BINARY r.codigo) "
            + "and (BINARY o.descricao <=> BINARY r.descricao) "
            + "and (BINARY o.status <=> BINARY r.status) "
            + "and (o.cliente_id <=> r.cliente_id)",

            "(o.cliente_id <=> r.cliente_id) "
            + "and (o.armario_id <=> r.armario_id) "
            + "and (o.usuario_id <=> r.usuario_id) "
            + "and (BINARY o.status <=> BINARY r.status) "
            + "and (o.data_inicio <=> r.data_inicio) "
            + "and (o.data_fim <=> r.data_fim) "
            + "and (o.data_devolucao <=> r.data_devolucao)"
        };

        boolean registrosPreservados = true;

        try (Connection con = Conexao.getConexaoMySQL()) {

            for (int i = 0; i < tabelas.length; i++) {

                String tabela = tabelas[i];

                String sql = "select count(*) from buckster_ioo."
                            + tabela + " o "
                            + "left join buckster_ioo_restore_protegido."
                            + tabela + " r on r.id = o.id "
                            + "where r.id is null or not ("
                            + comparacoes[i] + ")";

                try (PreparedStatement comando =
                            con.prepareStatement(sql);
                        ResultSet rs = comando.executeQuery()) {

                    if (!rs.next() || rs.getInt(1) != 0) {

                        registrosPreservados = false;
                    }
                }

                String sqlInverso = "select count(*) "
                                + "from buckster_ioo_restore_protegido."
                                + tabela + " r "
                                + "left join buckster_ioo."
                                + tabela + " o on o.id = r.id "
                                + "where o.id is null";

                try (PreparedStatement comando =
                            con.prepareStatement(sqlInverso);
                        ResultSet rs = comando.executeQuery()) {

                    if (!rs.next() || rs.getInt(1) != 0) {

                        registrosPreservados = false;
                    }
                }
            }
        }

        registrar(
                "REG-08 - Registros originais preservados",
                registrosPreservados);
    }

    private static void testarRegressao() throws Exception {

        System.out.println();
        System.out.println(
                "===== TESTES DE REGRESSAO =====");

        testarOperacoesCliente();

        testarExclusaoUsuario();

        testarConsultasReservas();

        testarPreservacaoRegistros();
    }

    private static boolean dadosUsuarioIguais(Usuario esperado, Usuario encontrado) {

        return esperado != null
                && encontrado != null
                && esperado.getId() == encontrado.getId()
                && Objects.equals(
                        esperado.getNome(), encontrado.getNome())
                && Objects.equals(
                        esperado.getEmail(), encontrado.getEmail())
                && Objects.equals(
                        esperado.getLogin(), encontrado.getLogin())
                && encontrado.getSenha() == null;
    }

    private static Usuario copiarUsuario(Usuario original) {

        Usuario copia = new Usuario();

        copia.setId(original.getId());
        copia.setNome(original.getNome());
        copia.setEmail(original.getEmail());
        copia.setLogin(original.getLogin());

        return copia;
    }

}
