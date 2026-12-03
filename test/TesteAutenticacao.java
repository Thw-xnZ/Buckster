/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import DAO.PessoaDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import model.Usuario;
import util.Conexao;
import util.SenhaUtil;

/**
 *
 * @author pablo
 */
public class TesteAutenticacao {

    private static final PessoaDAO dao = new PessoaDAO();

    private static int aprovados = 0;
    private static int reprovados = 0;

    private static boolean execucaoAutorizada = false;

    private static final int TOTAL_TESTES_AUTENTICACAO = 21;

    public static void main(String[] args) throws Exception {


        System.out.println(
                "Iniciando testes de autenticacao...");

        int totalEsperado = TOTAL_TESTES_AUTENTICACAO;

        if (!execucaoAutorizada) {

            System.out.println(
                    "Execucao dos testes ainda nao autorizada.");

            exibirResumo(totalEsperado, false);

            return;
        }

        boolean execucaoConcluida = false;

        Throwable erroOriginal = null;

        try {

            validarAmbiente();

            if (!registrosOriginaisPreservados()) {

                throw new IllegalStateException(
                        "Estado inicial dos registros divergente.");
            }

            System.out.println(
                    "Estado inicial dos registros validado.");

            testarAutenticacaoProtegida();

            testarCredenciaisInvalidas();

            registrar("AUT-21 - Registros originais preservados",
                    registrosOriginaisPreservados());

            execucaoConcluida = true;

        } catch (Exception | Error ex) {

            erroOriginal = ex;

            throw ex;

        } finally {

            try {

                exibirResumo(
                        totalEsperado, execucaoConcluida);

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

        if (aprovados != totalEsperado || reprovados != 0) {

            throw new IllegalStateException(
                    "Contabilizacao final inconsistente.");
        }
    }

    private static void registrar(String teste, boolean resultado) {

        if (resultado) {

            aprovados++;

            System.out.println(
                    "[APROVADO] " + teste);

        } else {

            reprovados++;

            System.out.println(
                    "[REPROVADO] " + teste);

            throw new IllegalStateException(
                    "Falha no cenario: " + teste);
        }
    }

    private static void exibirResumo(int totalEsperado, boolean execucaoConcluida) {

        System.out.println();
        System.out.println("===== RESULTADO DOS TESTES =====");

        System.out.println(
                "Total esperado: " + totalEsperado);

        System.out.println(
                "Total registrado: "
                + (aprovados + reprovados));

        System.out.println("Aprovados: " + aprovados);

        System.out.println("Reprovados: " + reprovados);

        System.out.println(
                "Fluxo concluido: "
                + (execucaoConcluida ? "SIM" : "NAO"));

        if (!execucaoAutorizada) {

            System.out.println("RESULTADO: NAO AUTORIZADO");

        } else if (reprovados > 0) {

            System.out.println("RESULTADO: REPROVADO");

        } else if (!execucaoConcluida) {

            System.out.println("RESULTADO: INTERROMPIDO");

        } else if (aprovados == totalEsperado) {

            System.out.println("RESULTADO: APROVADO");

        } else {

            System.out.println("RESULTADO: INCONSISTENTE");
        }
    }

    private static void validarAmbiente() throws Exception {

        String sql = "select database() as banco, @@port as porta, @@session.foreign_key_checks as fk";

        try (Connection con = Conexao.getConexaoMySQL();
                PreparedStatement comando =
                        con.prepareStatement(sql);
                ResultSet rs = comando.executeQuery()) {

            if (!rs.next()
                    || !"buckster_ioo".equals(
                            rs.getString("banco"))
                    || rs.getInt("porta") != 3307
                    || rs.getInt("fk") != 1) {

                throw new IllegalStateException(
                        "Ambiente de execucao invalido.");
            }
        }

        System.out.println(
                "Ambiente de execucao validado.");
    }

    private static boolean registrosOriginaisPreservados() throws Exception {

        String[] tabelas = {
            "pessoa",
            "cliente",
            "usuario",
            "armarios",
            "ordemreserva"
        };

        String[] comparacoes = {

            "(binary o.nome <=> binary r.nome)",

            "(binary o.curso <=> binary r.curso) "
            + "and (binary o.telefone <=> binary r.telefone)",

            "(binary o.email <=> binary r.email) "
            + "and (binary o.login <=> binary r.login) "
            + "and (binary o.senha <=> binary r.senha)",

            "(binary o.codigo <=> binary r.codigo) "
            + "and (binary o.descricao <=> binary r.descricao) "
            + "and (binary o.status <=> binary r.status) "
            + "and (o.cliente_id <=> r.cliente_id)",

            "(o.cliente_id <=> r.cliente_id) "
            + "and (o.armario_id <=> r.armario_id) "
            + "and (o.usuario_id <=> r.usuario_id) "
            + "and (binary o.status <=> binary r.status) "
            + "and (o.data_inicio <=> r.data_inicio) "
            + "and (o.data_fim <=> r.data_fim) "
            + "and (o.data_devolucao <=> r.data_devolucao)"
        };

        int[] quantidadesEsperadas = {3, 2, 1, 9, 11};

        try (Connection con = Conexao.getConexaoMySQL()) {

            for (int i = 0; i < tabelas.length; i++) {

                String tabela = tabelas[i];

                String sqlQuantidade =
                        "select count(*) from buckster_ioo." + tabela;

                try (PreparedStatement comando =
                        con.prepareStatement(sqlQuantidade);
                        ResultSet rs = comando.executeQuery()) {

                    if (!rs.next()
                            || rs.getInt(1) != quantidadesEsperadas[i]) {

                        return false;
                    }
                }

                String sql =
                        "select count(*) from buckster_ioo."
                        + tabela
                        + " o left join buckster_ioo_restore_protegido."
                        + tabela
                        + " r on r.id = o.id "
                        + "where r.id is null or not ("
                        + comparacoes[i] + ")";

                try (PreparedStatement comando =
                        con.prepareStatement(sql);
                        ResultSet rs = comando.executeQuery()) {

                    if (!rs.next() || rs.getInt(1) != 0) {

                        return false;
                    }
                }

                String sqlInverso =
                        "select count(*) "
                        + "from buckster_ioo_restore_protegido."
                        + tabela
                        + " r left join buckster_ioo."
                        + tabela
                        + " o on o.id = r.id "
                        + "where o.id is null";

                try (PreparedStatement comando =
                        con.prepareStatement(sqlInverso);
                        ResultSet rs = comando.executeQuery()) {

                    if (!rs.next() || rs.getInt(1) != 0) {

                        return false;
                    }
                }
            }
        }

        return true;
    }

    private static Usuario criarUsuarioTeste(String senha) {

        String identificador = UUID.randomUUID().toString();

        Usuario usuario = new Usuario();

        usuario.setNome("Usuario Teste Autenticacao " + identificador);

        usuario.setEmail("autenticacao." + identificador + "@example.com");

        usuario.setLogin("aut_" + identificador);

        usuario.setSenha(senha);

        return usuario;
    }

    private static boolean dadosUsuarioIguais(Usuario esperado, Usuario encontrado) {

        return esperado != null
                && encontrado != null
                && esperado.getId() == encontrado.getId()
                && Objects.equals(
                        esperado.getNome(),
                        encontrado.getNome())
                && Objects.equals(
                        esperado.getEmail(),
                        encontrado.getEmail())
                && Objects.equals(
                        esperado.getLogin(),
                        encontrado.getLogin())
                && encontrado.getSenha() == null;
    }

    private static void validarIdentidadeUsuarioTeste(Usuario usuario) {

        if (usuario == null
                || usuario.getId() <= 0
                || usuario.getId() == 4
                || usuario.getId() == 5
                || usuario.getId() == 6
                || usuario.getNome() == null
                || !usuario.getNome().startsWith(
                        "Usuario Teste Autenticacao ")
                || usuario.getLogin() == null
                || !usuario.getLogin().startsWith("aut_")
                || usuario.getEmail() == null
                || !usuario.getEmail().startsWith(
                        "autenticacao.")
                || !usuario.getEmail().endsWith(
                        "@example.com")) {

            throw new IllegalStateException(
                    "Identidade de usuario temporario invalida.");
        }
    }

    private static String consultarCredencial(Usuario usuario) throws Exception {

        validarIdentidadeUsuarioTeste(usuario);

        String sql = "select u.senha "
                + "from usuario u "
                + "inner join pessoa p on p.id = u.id "
                + "where u.id = ? "
                + "and binary u.email = binary ? "
                + "and binary u.login = binary ? "
                + "and binary p.nome = binary ?";

        try (Connection con = Conexao.getConexaoMySQL();
                PreparedStatement comando =
                        con.prepareStatement(sql)) {

            comando.setInt(1, usuario.getId());
            comando.setString(2, usuario.getEmail());
            comando.setString(3, usuario.getLogin());
            comando.setString(4, usuario.getNome());

            try (ResultSet rs = comando.executeQuery()) {

                if (!rs.next()) {

                    throw new IllegalStateException(
                            "Usuario temporario nao encontrado.");
                }

                return rs.getString("senha");
            }
        }
    }

    private static void alterarCredencialTeste(Usuario usuario, String credencialEsperada, String novaCredencial) throws Exception {

        validarIdentidadeUsuarioTeste(usuario);

        if (!execucaoAutorizada) {

            throw new IllegalStateException(
                    "Alteracao de teste nao autorizada.");
        }

        String sql = "update usuario u "
                + "inner join pessoa p on p.id = u.id "
                + "set u.senha = ? "
                + "where u.id = ? "
                + "and binary u.email = binary ? "
                + "and binary u.login = binary ? "
                + "and binary p.nome = binary ? "
                + "and binary u.senha = binary ?";

        try (Connection con = Conexao.getConexaoMySQL()) {

            con.setAutoCommit(false);

            try {

                try (PreparedStatement comando =
                        con.prepareStatement(sql)) {

                    comando.setString(1, novaCredencial);
                    comando.setInt(2, usuario.getId());
                    comando.setString(3, usuario.getEmail());
                    comando.setString(4, usuario.getLogin());
                    comando.setString(5, usuario.getNome());
                    comando.setString(6, credencialEsperada);

                    if (comando.executeUpdate() != 1) {

                        throw new SQLException(
                                "Credencial temporaria nao alterada.");
                    }
                }

                con.commit();

            } catch (SQLException | RuntimeException ex) {

                try {

                    con.rollback();

                } catch (SQLException erroRollback) {

                    ex.addSuppressed(erroRollback);
                }

                throw ex;
            }
        }
    }

    private static void limparUsuarioTeste(Usuario usuario) throws Exception {

        if (usuario == null || usuario.getId() <= 0) {

            return;
        }

        try {

            validarIdentidadeUsuarioTeste(usuario);

            Usuario encontrado =
                    dao.consultarUsuario(usuario.getId());

            if (encontrado != null) {

                if (!dadosUsuarioIguais(
                        usuario, encontrado)) {

                    throw new IllegalStateException(
                            "Identidade divergente durante limpeza.");
                }

                dao.excluir(usuario);
            }

            if (dao.consultarUsuario(usuario.getId()) != null) {

                throw new IllegalStateException(
                        "Usuario temporario nao removido.");
            }

            String sql =
                    "select count(*) from pessoa where id = ?";

            try (Connection con = Conexao.getConexaoMySQL();
                    PreparedStatement comando =
                            con.prepareStatement(sql)) {

                comando.setInt(1, usuario.getId());

                try (ResultSet rs = comando.executeQuery()) {

                    if (!rs.next() || rs.getInt(1) != 0) {

                        throw new IllegalStateException(
                                "Pessoa temporaria residual.");
                    }
                }
            }

        } finally {

            usuario.setSenha(null);
        }
    }

    private static void testarAutenticacaoProtegida() throws Exception {

            System.out.println();
            System.out.println(
                    "===== TESTES DE AUTENTICACAO PROTEGIDA =====");

            String senhaOriginal = " SenhaTeste@123 ";
            String novaSenha = "NovaSenha@456";

            Usuario usuario = criarUsuarioTeste(senhaOriginal);

            Throwable erroOriginal = null;

            try {

                dao.cadastrar(usuario);

                String hashOriginal =
                        consultarCredencial(usuario);

                if (hashOriginal == null
                        || !hashOriginal.startsWith(
                                "pbkdf2-sha256$600000$")
                        || hashOriginal.length() != 90
                        || !SenhaUtil.verificarSenha(
                                senhaOriginal, hashOriginal)) {

                    throw new IllegalStateException(
                            "Credencial inicial de teste invalida.");
                }

                Usuario autenticado = dao.autenticar(
                        usuario.getEmail(), senhaOriginal);

                registrar("AUT-01 - Credenciais corretas",
                        dadosUsuarioIguais(usuario, autenticado));

                registrar("AUT-02 - Senha incorreta",
                        dao.autenticar(
                                usuario.getEmail(),
                                "SenhaIncorreta@123") == null);

                registrar("AUT-03 - E-mail inexistente",
                        dao.autenticar(
                                UUID.randomUUID() + "@example.com",
                                senhaOriginal) == null);

                registrar("AUT-04 - E-mail em maiusculas",
                        dadosUsuarioIguais(
                                usuario,
                                dao.autenticar(
                                        usuario.getEmail()
                                                .toUpperCase(Locale.ROOT),
                                        senhaOriginal)));

                registrar("AUT-05 - Espacos externos no e-mail",
                        dadosUsuarioIguais(
                                usuario,
                                dao.autenticar(
                                        " " + usuario.getEmail() + " ",
                                        senhaOriginal)));

                registrar("AUT-06 - E-mail nulo",
                        dao.autenticar(
                                null, senhaOriginal) == null);

                registrar("AUT-07 - E-mail vazio",
                        dao.autenticar(
                                "", senhaOriginal) == null);

                registrar("AUT-08 - E-mail somente com espacos",
                        dao.autenticar(
                                "   ", senhaOriginal) == null);

                registrar("AUT-09 - E-mail acima do limite",
                        dao.autenticar(
                                "a".repeat(139) + "@example.com",
                                senhaOriginal) == null);

                registrar("AUT-10 - Senha nula",
                        dao.autenticar(
                                usuario.getEmail(), null) == null);

                registrar("AUT-11 - Senha vazia",
                        dao.autenticar(
                                usuario.getEmail(), "") == null);

                registrar("AUT-12 - Senha acima do limite",
                        dao.autenticar(
                                usuario.getEmail(),
                                "a".repeat(129)) == null);

                registrar("AUT-13 - Senha com espacos",
                        dadosUsuarioIguais(
                                usuario,
                                dao.autenticar(
                                        usuario.getEmail(),
                                        senhaOriginal)));

                registrar("AUT-14 - Senha sem os espacos originais",
                        dao.autenticar(
                                usuario.getEmail(),
                                senhaOriginal.trim()) == null);

                registrar("AUT-15 - Tentativa de SQL Injection",
                        dao.autenticar(
                                "' OR '1'='1' -- ",
                                senhaOriginal) == null);

                registrar("AUT-16 - Objeto sem credencial",
                        autenticado != null
                        && autenticado.getSenha() == null);

                // Verificar o hash antes da alteracao de senha.

                boolean hashOriginalPreservado =
                        Objects.equals(
                                hashOriginal,
                                consultarCredencial(usuario));

                // Alterar a senha utilizando o proprio DAO.

                usuario.setSenha(novaSenha);

                dao.atualizar(usuario);

                String novoHash = consultarCredencial(usuario);

                registrar("AUT-17 - Autenticacao apos alterar senha",
                        novoHash != null
                        && !Objects.equals(hashOriginal, novoHash)
                        && dadosUsuarioIguais(
                                usuario,
                                dao.autenticar(
                                        usuario.getEmail(), novaSenha))
                        && dao.autenticar(
                                usuario.getEmail(),
                                senhaOriginal) == null);

                registrar("AUT-18 - Hash preservado nos logins",
                        hashOriginalPreservado
                        && Objects.equals(
                                novoHash,
                                consultarCredencial(usuario)));

            } catch (Exception | Error ex) {

                erroOriginal = ex;

                throw ex;

            } finally {

                try {

                    limparUsuarioTeste(usuario);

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

    private static void testarCredenciaisInvalidas() throws Exception {

        System.out.println();
        System.out.println(
                "===== TESTES DE CREDENCIAIS INVALIDAS =====");

        Usuario usuario =
                criarUsuarioTeste("SenhaTeste@789");

        Throwable erroOriginal = null;

        try {

            dao.cadastrar(usuario);

            String hashOriginal =
                    consultarCredencial(usuario);

            if (hashOriginal == null
                    || !SenhaUtil.verificarSenha(
                            "SenhaTeste@789", hashOriginal)) {

                throw new IllegalStateException(
                        "Credencial inicial de teste invalida.");
            }

            String hashMalformado =
                    "pbkdf2-sha256$600000$invalido$invalido";

            alterarCredencialTeste(
                    usuario,
                    hashOriginal,
                    hashMalformado);

            registrar("AUT-19 - Hash malformado",
                    dao.autenticar(
                            usuario.getEmail(),
                            "SenhaTeste@789") == null
                    && dao.autenticar(
                            usuario.getEmail(),
                            hashMalformado) == null
                    && Objects.equals(
                            hashMalformado,
                            consultarCredencial(usuario)));

            // Credencial ficticia, exclusiva deste teste.

            String credencialLegadaFicticia = "908172";

            alterarCredencialTeste(
                    usuario,
                    hashMalformado,
                    credencialLegadaFicticia);

            registrar("AUT-20 - Credencial em texto simples recusada",
                    dao.autenticar(
                            usuario.getEmail(),
                            credencialLegadaFicticia) == null
                    && Objects.equals(
                            credencialLegadaFicticia,
                            consultarCredencial(usuario)));

        } catch (Exception | Error ex) {

            erroOriginal = ex;

            throw ex;

        } finally {

            try {

                limparUsuarioTeste(usuario);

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
}
