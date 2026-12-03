/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import model.Pessoa;
import model.Cliente;
import model.Usuario;
import util.Conexao;
import java.security.GeneralSecurityException;
import java.util.Locale;
import util.SenhaUtil;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author pablo
 */
public class PessoaDAO {

    private String normalizarEmail(String email) throws SQLException {

        if (email == null) {
            throw new SQLException(
                    "O e-mail deve ser informado.");
        }

        String emailNormalizado
                = email.trim().toLowerCase(Locale.ROOT);

        if (emailNormalizado.isEmpty()) {
            throw new SQLException(
                    "O e-mail deve ser informado.");
        }

        if (emailNormalizado.length() > 150) {
            throw new SQLException(
                    "O e-mail deve possuir no maximo 150 caracteres.");
        }

        return emailNormalizado;
    }

    private String prepararNovaSenha(String senha) throws SQLException {

        try {

            SenhaUtil.validarNovaSenha(senha);

            return SenhaUtil.gerarHash(senha);

        } catch (IllegalArgumentException ex) {

            throw new SQLException(ex.getMessage(), ex);

        } catch (GeneralSecurityException ex) {

            throw new SQLException(
                    "Nao foi possivel proteger a senha.", ex);
        }
    }

    public void cadastrar(Pessoa p) throws ClassNotFoundException, SQLException {
        if (!(p instanceof Cliente) && !(p instanceof Usuario)) {
            throw new SQLException("Tipo de pessoa inválido.");
        }

        String emailNormalizado = null;
        String senhaProtegida = null;

        // Preparar as credenciais antes de abrir a transacao
        if (p instanceof Usuario) {

            Usuario u = (Usuario) p;

            emailNormalizado = normalizarEmail(u.getEmail());
            senhaProtegida = prepararNovaSenha(u.getSenha());
        }

        int idGerado;

        try (Connection con = Conexao.getConexaoMySQL()) {

            con.setAutoCommit(false);

            try {
                // Cadastrar os dados principais da pessoa
                String sqlPessoa = "insert into pessoa (nome) values (?)";
                try (PreparedStatement comando = con.prepareStatement(sqlPessoa, Statement.RETURN_GENERATED_KEYS)) {

                    comando.setString(1, p.getNome());

                    if (comando.executeUpdate() != 1) {
                        throw new SQLException(
                                "Não foi possível cadastrar a pessoa.");
                    }

                    // Comando para recuperar o ID gerado pelo MySQL
                    try (ResultSet rs = comando.getGeneratedKeys()) {
                        if (rs.next()) {
                            idGerado = rs.getInt(1);
                        } else {
                            throw new SQLException("Não foi possivel recuperar o ID.");
                        }
                    }
                }

                // Cadastrar os dados especificos da pessoa (Usuario ou Cliente)
                // Esse if testa se o objeto p referenciado é um cliente, se for, da continuidade
                if (p instanceof Cliente) {

                    Cliente c = (Cliente) p;

                    String sqlCliente = "insert into cliente (id, curso, telefone) " + "values (?, ?, ?)";

                    try (PreparedStatement comando = con.prepareStatement(sqlCliente)) {

                        comando.setInt(1, idGerado);
                        comando.setString(2, c.getCurso());
                        comando.setString(3, c.getTelefone());

                        if (comando.executeUpdate() != 1) {
                            throw new SQLException("Não foi possivel cadastrar o cliente.");
                        }
                    }

                    // se o If anterior não for um cliente, automaticamente vem para o else para testar se é um usuario
                } else if (p instanceof Usuario) {

                    Usuario u = (Usuario) p;

                    String sqlUsuario = "insert into usuario (id, email, login, senha) " + "values (?, ?, ?, ?)";

                    try (PreparedStatement comando = con.prepareStatement(sqlUsuario)) {

                        comando.setInt(1, idGerado);
                        comando.setString(2, emailNormalizado);
                        comando.setString(3, u.getLogin());
                        comando.setString(4, senhaProtegida);

                        if (comando.executeUpdate() != 1) {
                            throw new SQLException("Não foi possivel cadastrar o usuário.");
                        }
                    }
                }

                // aqui o commit faz a confirmação dos dados no banco de dados
                con.commit();

            } catch (SQLException | RuntimeException ex) {

                // O SQLException se captado por algum erro no processo realiza um rollback, para evitar
                // inconsistencia do banco diante a um erro
                try {
                    con.rollback();
                } catch (SQLException erroRollback) {
                    ex.addSuppressed(erroRollback);
                }

                throw ex;
            }

            p.setId(idGerado);

            if (p instanceof Usuario) {
                Usuario u = (Usuario) p;

                u.setEmail(emailNormalizado);
                u.setSenha(null);
            }
        }
    }

    public Cliente consultarCliente(int id) throws ClassNotFoundException, SQLException {

        String sql = "select pessoa.id, pessoa.nome, "
                + "cliente.curso, cliente.telefone "
                + "from pessoa "
                + "INNER JOIN cliente on pessoa.id = cliente.id "
                + "where pessoa.id = ?";

        try (Connection con = Conexao.getConexaoMySQL(); PreparedStatement comando = con.prepareStatement(sql)) {

            comando.setInt(1, id);

            // Aqui ele pega o resultado da busca e coloca dentro do objeto rs, para podermos retirar as informações que desejamos
            // como o id, nome, curso e telefone do cliente
            try (ResultSet rs = comando.executeQuery()) {

                if (rs.next()) {

                    Cliente cliente = new Cliente();

                    cliente.setId(rs.getInt("id"));
                    cliente.setNome(rs.getString("nome"));
                    cliente.setCurso(rs.getString("curso"));
                    cliente.setTelefone(rs.getString("telefone"));

                    return cliente;
                }
            }
        }

        return null;
    }

    public Usuario consultarUsuario(int id) throws ClassNotFoundException, SQLException {

        String sql = "select pessoa.id, pessoa.nome, usuario.email, usuario.login from pessoa INNER JOIN usuario on pessoa.id = usuario.id where pessoa.id = ?";

        try (Connection con = Conexao.getConexaoMySQL(); PreparedStatement comando = con.prepareStatement(sql)) {

            comando.setInt(1, id);

            // Aqui ele pega o resultado da busca e coloca dentro do objeto rs, para podermos retirar as informações que desejamos
            // como o id, nome, email e login do usuario
            try (ResultSet rs = comando.executeQuery()) {

                if (rs.next()) {

                    Usuario usuario = new Usuario();

                    usuario.setId(rs.getInt("id"));
                    usuario.setNome(rs.getString("nome"));
                    usuario.setEmail(rs.getString("email"));
                    usuario.setLogin(rs.getString("login"));

                    return usuario;
                }
            }
        }

        return null;
    }
    
    public Usuario autenticar(String email, String senha) throws ClassNotFoundException, SQLException {

        // Validar os dados informados.

        if (email == null
                || senha == null
                || senha.isEmpty()
                || senha.codePointCount(0, senha.length()) > 128) {

            return null;
        }

        String emailNormalizado;

        try {

            emailNormalizado = normalizarEmail(email);

        } catch (SQLException ex) {

            return null;
        }

        String sql = "select p.id, p.nome, "
                + "u.email, u.login, u.senha "
                + "from pessoa p "
                + "inner join usuario u on p.id = u.id "
                + "where u.email = ?";

        Usuario usuario = null;
        String senhaArmazenada = null;

        // Localizar o usuario pelo e-mail.

        try (Connection con = Conexao.getConexaoMySQL();
                PreparedStatement comando =
                        con.prepareStatement(sql)) {

            comando.setString(1, emailNormalizado);

            try (ResultSet rs = comando.executeQuery()) {

                if (rs.next()) {

                    usuario = new Usuario();

                    usuario.setId(rs.getInt("id"));
                    usuario.setNome(rs.getString("nome"));
                    usuario.setEmail(rs.getString("email"));
                    usuario.setLogin(rs.getString("login"));

                    senhaArmazenada = rs.getString("senha");
                }
            }
        }

        // Recusar usuarios inexistentes ou
        // credenciais ausentes.

        if (usuario == null
                || senhaArmazenada == null
                || senhaArmazenada.isEmpty()) {

            return null;
        }

        // Verificar exclusivamente credenciais protegidas.

        try {

            if (!SenhaUtil.verificarSenha(
                    senha, senhaArmazenada)) {

                return null;
            }

        } catch (GeneralSecurityException ex) {

            throw new SQLException(
                    "Nao foi possivel verificar a credencial.",
                    ex);
        }

        // Retornar o usuario sem a credencial.

        usuario.setSenha(null);

        return usuario;
    }

    public void atualizar(Pessoa p) throws ClassNotFoundException, SQLException {

        if (!(p instanceof Cliente) && !(p instanceof Usuario)) {
            throw new SQLException("Tipo de pessoa inválido.");
        }

        String emailNormalizado = null;
        String senhaProtegida = null;

        // Prepara as credenciais antes de abrir a transação
        if (p instanceof Usuario) {
           Usuario u = (Usuario) p;

           emailNormalizado = normalizarEmail(u.getEmail());

           // Gerar um novo hash somente se a senha for informada
           if (u.getSenha() != null && !u.getSenha().isEmpty()){
               senhaProtegida = prepararNovaSenha(u.getSenha());
           }
        }

        try (Connection con = Conexao.getConexaoMySQL()) {

            con.setAutoCommit(false);

            try {
                // Atualiza os dados comuns da pessoa
                String sqlPessoa = "update pessoa set nome = ? where id = ?";

                try (PreparedStatement comando = con.prepareStatement(sqlPessoa)) {

                    comando.setString(1, p.getNome());
                    comando.setInt(2, p.getId());

                    int linhasAfetadas = comando.executeUpdate();

                    if (linhasAfetadas == 0) {
                        throw new SQLException("Pessoa não encontrada.");
                    }
                }

                // Atualiza os dados específicos do Cliente
                if (p instanceof Cliente) {

                    Cliente c = (Cliente) p;

                    String sqlCliente = "update cliente set curso = ?, telefone = ? where id = ?";

                    try (PreparedStatement comando = con.prepareStatement(sqlCliente)) {

                        comando.setString(1, c.getCurso());
                        comando.setString(2, c.getTelefone());
                        comando.setInt(3, c.getId());

                        if (comando.executeUpdate() == 0) {
                            throw new SQLException("Cliente não encontrado.");
                        }
                    }

                // Atualiza os dados específicos do Usuario
                } else if (p instanceof Usuario) {

                    Usuario u = (Usuario) p;

                    String sqlUsuario;

                    if (senhaProtegida == null) {

                        // Preservar a senha existente
                        sqlUsuario = "update usuario set email = ?, login = ? where id = ?";
                    } else {

                        // Atualizar a senha
                        sqlUsuario = "update usuario set email = ?, login = ?, senha = ? where id = ?";
                    }

                    try (PreparedStatement comando = con.prepareStatement(sqlUsuario)) {

                        comando.setString(1, emailNormalizado);
                        comando.setString(2, u.getLogin());

                        if (senhaProtegida == null) {

                            comando.setInt(3, u.getId());
                        } else {

                            comando.setString(3, senhaProtegida);
                            comando.setInt(4, u.getId());
                        }

                        if (comando.executeUpdate() == 0) {
                            throw new SQLException("Usuário não encontrado.");
                        }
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

            if (p instanceof Usuario) {

                Usuario u = (Usuario) p;

                u.setEmail(emailNormalizado);
                u.setSenha(null);
            }
        }
    }

    public void excluir(Pessoa p) throws ClassNotFoundException, SQLException {

        if (!(p instanceof Cliente) && !(p instanceof Usuario)) {
            throw new SQLException("Tipo de pessoa inválido.");
        }

        try (Connection con = Conexao.getConexaoMySQL()) {

            con.setAutoCommit(false);

            try {

                // Verifica se é um cliente, se for, excluí os dados específicos do Cliente
                if (p instanceof Cliente) {

                    String sqlCliente = "delete from cliente where id = ?";

                    try (PreparedStatement comando = con.prepareStatement(sqlCliente)) {

                        comando.setInt(1, p.getId());

                        if (comando.executeUpdate() == 0) {
                            throw new SQLException("Cliente não encontrado.");
                        }
                    }

                    // Se for um Usuario, exclui os dados específicos do Usuario
                } else if (p instanceof Usuario) {

                    // Leitura bloqueante atual, em ordem de chave primaria.
                    // Todas as exclusoes de usuarios pelo DAO usam a mesma ordem.
                    int total = 0;
                    boolean encontrado = false;
                    try (PreparedStatement bloqueio = con.prepareStatement(
                            "select id from usuario order by id for update");
                         ResultSet usuarios = bloqueio.executeQuery()) {
                        while (usuarios.next()) {
                            total++;
                            if (usuarios.getInt("id") == p.getId()) encontrado = true;
                        }
                    }
                    if (!encontrado) throw new SQLException("Usuário não encontrado.");
                    if (total <= 1) throw new SQLException(
                            "Não é possível excluir o último usuário.", "45000");

                    String sqlUsuario = "delete from usuario where id = ?";

                    try (PreparedStatement comando = con.prepareStatement(sqlUsuario)) {

                        comando.setInt(1, p.getId());

                        if (comando.executeUpdate() == 0) {
                            throw new SQLException("Usuário não encontrado.");
                        }
                    }
                }

                // Exclui os dados comuns da Pessoa
                String sqlPessoa = "delete from pessoa where id = ?";

                try (PreparedStatement comando = con.prepareStatement(sqlPessoa)) {

                    comando.setInt(1, p.getId());

                    if (comando.executeUpdate() == 0) {
                        throw new SQLException("Pessoa não encontrada.");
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

    // cria uma lista com todos os usuarios
    public List<Usuario> consultarTodosUsuarios() throws ClassNotFoundException, SQLException {

        String sql = "select pessoa.id, pessoa.nome, usuario.email, usuario.login from pessoa INNER JOIN usuario on pessoa.id = usuario.id order by pessoa.id";

        List<Usuario> lusu = new ArrayList<>();

        try (Connection con = Conexao.getConexaoMySQL();
                PreparedStatement comando = con.prepareStatement(sql);
                ResultSet rs = comando.executeQuery()) {

            while (rs.next()) {

                Usuario u = new Usuario();

                u.setId(rs.getInt("id"));
                u.setNome(rs.getString("nome"));
                u.setEmail(rs.getString("email"));
                u.setLogin(rs.getString("login"));

                lusu.add(u);
            }
        }

        return lusu;
    }

    // cria uma lista com todos os clientes
    public List<Cliente> consultarTodosClientes() throws ClassNotFoundException, SQLException {

        String sql = "select pessoa.id, pessoa.nome, cliente.curso, cliente.telefone from pessoa INNER JOIN cliente on pessoa.id = cliente.id order by pessoa.id";

        List<Cliente> lcli = new ArrayList<>();

        try (Connection con = Conexao.getConexaoMySQL();
                PreparedStatement comando = con.prepareStatement(sql);
                ResultSet rs = comando.executeQuery()) {

            while (rs.next()) {

                Cliente c = new Cliente();

                c.setId(rs.getInt("id"));
                c.setNome(rs.getString("nome"));
                c.setCurso(rs.getString("curso"));
                c.setTelefone(rs.getString("telefone"));

                lcli.add(c);
            }
        }

        return lcli;
    }
}
