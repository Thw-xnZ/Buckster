/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import enums.StatusArmario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Armario;
import model.Cliente;
import util.Conexao;

/**
 *
 * @author pablo
 */
public class ArmarioDAO {

    public void cadastrar(Armario a) throws ClassNotFoundException, SQLException {
        // Valida os dados cadastrais do armario
        if (a.getCodigo() == null || a.getCodigo().trim().isEmpty()) {
            throw new SQLException("Informe o codigo do armario.");
        }

        if (a.getDescricao() == null || a.getDescricao().trim().isEmpty()) {
            throw new SQLException("Informe a descricao do armario.");
        }

        String sql = "insert into armarios (codigo, descricao, status, cliente_id) values (?, ?, ?, null)";

        try (Connection con = Conexao.getConexaoMySQL();
                PreparedStatement comando = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            comando.setString(1, a.getCodigo());
            comando.setString(2, a.getDescricao());
            comando.setString(3, StatusArmario.DISPONIVEL.name());

            if (comando.executeUpdate() != 1) {
                throw new SQLException("Nao foi possivel cadastrar o armario.");
            }

            try (ResultSet rs = comando.getGeneratedKeys()) {

                if (rs.next()) {
                    a.setId(rs.getInt(1));
                } else {
                    throw new SQLException("Nao foi possivel recuperar o ID do armario.");
                }
            }

            // Sincroniza o objeto com os dados cadastrados
            a.setStatus(StatusArmario.DISPONIVEL);
            a.setCliente(null);
        }
    }

    public void deletar(Armario a) throws ClassNotFoundException, SQLException {
        try (Connection con = Conexao.getConexaoMySQL()) {

            con.setAutoCommit(false);

            try {

                // Consulta e bloqueia o armario
                String sqlConsulta = "select status, cliente_id "
                        + "from armarios where id = ? for update";

                try (PreparedStatement comando = con.prepareStatement(sqlConsulta)) {

                    comando.setInt(1, a.getId());

                    try (ResultSet rs = comando.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Armario nao encontrado.");
                        }

                        // Verifica o estado de ocupacao
                        if (!StatusArmario.DISPONIVEL.name().equals(rs.getString("status"))
                                || rs.getObject("cliente_id") != null) {

                            throw new SQLException("O armario possui ocupacao ou vinculo com cliente.");
                        }
                    }
                }

                // Verifica se o armario possui historico de reservas
                String sqlVerificacao = "select id from ordemreserva "
                        + "where armario_id = ? for update";

                try (PreparedStatement comando = con.prepareStatement(sqlVerificacao)) {

                    comando.setInt(1, a.getId());

                    try (ResultSet rs = comando.executeQuery()) {

                        if (rs.next()) {
                            throw new SQLException("O armario possui historico de reservas.");
                        }
                    }
                }

                // Exclui o armario
                String sqlDeletar = "delete from armarios where id = ?";

                try (PreparedStatement comando = con.prepareStatement(sqlDeletar)) {

                    comando.setInt(1, a.getId());

                    if (comando.executeUpdate() != 1) {
                        throw new SQLException("Nao foi possivel excluir o armario.");
                    }
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {

                try {

                    con.rollback();

                } catch (SQLException erroRollback) {

                    e.addSuppressed(erroRollback);

                }
                throw e;
            }
        }
    }

    public void atualizar(Armario a) throws ClassNotFoundException, SQLException {

        // Valida os dados cadastrais do armario
        if (a.getCodigo() == null || a.getCodigo().trim().isEmpty()) {
            throw new SQLException("Informe o codigo do armario.");
        }

        if (a.getDescricao() == null || a.getDescricao().trim().isEmpty()) {
            throw new SQLException("Informe a descricao do armario.");
        }

        String sql = "update armarios set codigo = ?, descricao = ? where id = ?";

        try (Connection con = Conexao.getConexaoMySQL();
             PreparedStatement comando = con.prepareStatement(sql)) {

            comando.setString(1, a.getCodigo());
            comando.setString(2, a.getDescricao());
            comando.setInt(3, a.getId());

            if (comando.executeUpdate() != 1) {
                throw new SQLException("Nao foi possivel atualizar o armario.");
            }
        }
    }

    public Armario consultarById(Armario a) throws ClassNotFoundException, SQLException {

        String sql = "select * from armarios where id = ?";

        try (Connection con = Conexao.getConexaoMySQL();
             PreparedStatement comando = con.prepareStatement(sql)) {

            comando.setInt(1, a.getId());

            try (ResultSet rs = comando.executeQuery()) {

                if (rs.next()) {

                    Armario arm = new Armario();

                    arm.setId(rs.getInt("id"));
                    arm.setCodigo(rs.getString("codigo"));
                    arm.setDescricao(rs.getString("descricao"));
                    arm.setStatus(StatusArmario.valueOf(rs.getString("status")));

                    int clienteId = rs.getInt("cliente_id");

                    if (!rs.wasNull()) {

                        PessoaDAO pessoaDAO = new PessoaDAO();
                        Cliente cliente = pessoaDAO.consultarCliente(clienteId);

                        arm.setCliente(cliente);
                    }

                    return arm;
                }

                return null;
            }
        }
    }

    public List<Armario> consultarTodos() throws ClassNotFoundException, SQLException {

        String sql = "select * from armarios";

        List<Armario> larm = new ArrayList<Armario>();

        try (Connection con = Conexao.getConexaoMySQL();
             PreparedStatement comando = con.prepareStatement(sql);
             ResultSet rs = comando.executeQuery()) {

            while (rs.next()) {

                Armario arm = new Armario();

                arm.setId(rs.getInt("id"));
                arm.setCodigo(rs.getString("codigo"));
                arm.setDescricao(rs.getString("descricao"));
                arm.setStatus(StatusArmario.valueOf(rs.getString("status")));

                int clienteId = rs.getInt("cliente_id");

                if (!rs.wasNull()) {

                    PessoaDAO pessoaDAO = new PessoaDAO();
                    Cliente cliente = pessoaDAO.consultarCliente(clienteId);

                    arm.setCliente(cliente);
                }

                larm.add(arm);
            }
        }

        return larm;
    }
}
