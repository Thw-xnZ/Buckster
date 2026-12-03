/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import model.OrdemReserva;
import util.Conexao;
import DAO.PessoaDAO;
import DAO.ArmarioDAO;
import model.Cliente;
import model.Usuario;
import model.Armario;
import enums.StatusReserva;
import enums.StatusArmario;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.sql.Types;

/**
 *
 * @author pablo
 */
public class OrdemReservaDAO {
    public void cadastrar(OrdemReserva o) throws ClassNotFoundException, SQLException {

        // Validações de data para a reserva
        if (o.getDataInicio() == null || o.getDataFim() == null){
            throw new SQLException("Informe as datas da reserva.");
        }

        if (!o.getDataInicio().equals(LocalDate.now())) {
            throw new SQLException("A reserva deve iniciar na data atual.");
        }

        if (o.getDataFim().isBefore(o.getDataInicio())) {
            throw new SQLException("A data final não pode ser anterior a data incial.");
        }

        try (Connection con = Conexao.getConexaoMySQL()){

            con.setAutoCommit(false);

            try {

                // Verificar se o armario está disponivel
                String sqlConsulta = "select status, cliente_id from armarios where id = ? for update";

                try (PreparedStatement comando = con.prepareStatement(sqlConsulta)) {

                    comando.setInt(1, o.getArmario().getId());

                    try (ResultSet rs = comando.executeQuery()) {

                        if(!rs.next()) {
                            throw new SQLException("Armario não encontrado.");
                        }

                        if (!StatusArmario.DISPONIVEL.name().equals(rs.getString("status")) || rs.getObject("cliente_id") != null) {
                            throw new SQLException("Armario indisponivel para reserva.");
                        }
                    }
                }

            // Verifica se o armario já possui uma reserva
            String sqlVerificacao = "select id from ordemreserva where armario_id = ? and status = ?";

            try(PreparedStatement comando = con.prepareStatement(sqlVerificacao)) {

                comando.setInt(1, o.getArmario().getId());
                comando.setString(2, StatusReserva.RESERVADO.name());

                try (ResultSet rs = comando.executeQuery()) {

                    if (rs.next()) {
                        throw new SQLException("O armario ja possui uma reserva ativa.");
                    }
                }
            }

            // Cadastra a ordem de Reserva
            String sqlReserva = "insert into ordemreserva " + "(cliente_id, armario_id, usuario_id, status, data_inicio, data_fim) " + "values (?, ?, ?, ?, ?, ?)";

            int idGerado;

            try (PreparedStatement comando = con.prepareStatement(sqlReserva, PreparedStatement.RETURN_GENERATED_KEYS)) {

                comando.setInt(1, o.getCliente().getId());
                comando.setInt(2, o.getArmario().getId());
                comando.setInt(3, o.getUsuario().getId());
                comando.setString(4, StatusReserva.RESERVADO.name());
                comando.setDate(5, Date.valueOf(o.getDataInicio()));
                comando.setDate(6, Date.valueOf(o.getDataFim()));

                comando.executeUpdate();

                try (ResultSet rs = comando.getGeneratedKeys()) {

                    if (rs.next()) {
                        idGerado = rs.getInt(1);
                    } else {
                        throw new SQLException("Não foi possivel recuperar o ID da reserva.");
                    }
                }
            }

            // Atualiza o Status do armario
            String sqlArmario = "update armarios set status = ?, cliente_id = ? where id = ?";

            try (PreparedStatement comando = con.prepareStatement(sqlArmario)) {

                comando.setString(1, StatusArmario.OCUPADO.name());
                comando.setInt(2, o.getCliente().getId());
                comando.setInt(3, o.getArmario().getId());

                if (comando.executeUpdate() != 1) {
                    throw new SQLException("Não foi possivel atualizar o armario.");
                }
            }

            con.commit();

            o.setId(idGerado);
            o.setStatus(StatusReserva.RESERVADO);
            o.getArmario().setStatus(StatusArmario.OCUPADO);
            o.getArmario().setCliente(o.getCliente());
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

    public void atualizar(OrdemReserva o) throws ClassNotFoundException, SQLException {

        // Valida a nova data final
        if (o.getDataFim() == null) {
            throw new SQLException("Informe a nova data final da Reserva.");
        }

        if (o.getDataFim().isBefore(LocalDate.now())) {
            throw new SQLException("A data final nao pode ser anterior a data atual.");
        }

        try (Connection con = Conexao.getConexaoMySQL()){

            con.setAutoCommit(false);

            try {
                // Consulta e bloqueia a reserva
                String sqlConsulta = "select status, data_inicio from ordemreserva where id = ? for update";

                try (PreparedStatement comando = con.prepareStatement(sqlConsulta)) {

                    comando.setInt(1, o.getId());

                    try (ResultSet rs = comando.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Reserva nao encontrada.");
                        }

                        // Verifica se a reserva está ativa
                        if (!StatusReserva.RESERVADO.name().equals(rs.getString("status"))) {
                            throw new SQLException("A reserva nao esta ativa.");
                        }

                        LocalDate dataInicio = rs.getDate("data_inicio").toLocalDate();

                        // Testa se a nova data é valida em relação a data de inicio
                        if (o.getDataFim().isBefore(dataInicio)) {
                            throw new SQLException("A data final nao pode ser anterior a inicial.");
                        }
                    }
                }

                // Atualiza a data final da reserva
                String sqlAtualizar = "update ordemreserva set data_fim = ? where id = ?";

                try (PreparedStatement comando = con.prepareStatement(sqlAtualizar)) {

                    comando.setDate(1, Date.valueOf(o.getDataFim()));
                    comando.setInt(2, o.getId());

                    if (comando.executeUpdate() != 1) {
                        throw new SQLException("Nao foi possivel atualizar a reserva.");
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

    public OrdemReserva consultarById(OrdemReserva o) throws ClassNotFoundException, SQLException {
        try (Connection con = Conexao.getConexaoMySQL();
             PreparedStatement comando = con.prepareStatement("select * from ordemreserva where id = ?")) {

            comando.setInt(1, o.getId());

            try (ResultSet rs = comando.executeQuery()) {

                if(rs.next()) {
                    OrdemReserva ordem = new OrdemReserva();

                    ordem.setId(rs.getInt("id"));
                    ordem.setStatus(StatusReserva.valueOf(rs.getString("status")));
                    ordem.setDataInicio(rs.getDate("data_inicio").toLocalDate());
                    ordem.setDataFim(rs.getDate("data_fim").toLocalDate());

                    Date dataDevolucao = rs.getDate("data_devolucao");

                    if (dataDevolucao != null) {
                        ordem.setDataDevolucao(dataDevolucao.toLocalDate());
                    } else {
                        ordem.setDataDevolucao(null);
                    }

                    // Criando uma PessoaDAO para poder retornar os Clientes e Usuarios
                    PessoaDAO pessoaDAO = new PessoaDAO();

                    Cliente cliente = pessoaDAO.consultarCliente(rs.getInt("cliente_id"));
                    Usuario usuario = pessoaDAO.consultarUsuario(rs.getInt("usuario_id"));

                    // Criando ArmarioDAO e Armario para poder retornar o armario dentro da ordemReserva
                    ArmarioDAO armarioDAO = new ArmarioDAO();

                    Armario armarioConsulta = new Armario();

                    armarioConsulta.setId(rs.getInt("armario_id"));

                    Armario armario = armarioDAO.consultarById(armarioConsulta);

                    ordem.setCliente(cliente);
                    ordem.setUsuario(usuario);
                    ordem.setArmario(armario);




                    return ordem;
                }




                return null;
            }
        }
    }

    public List<OrdemReserva> consultarTodos() throws ClassNotFoundException, SQLException {
        try (Connection con = Conexao.getConexaoMySQL();
             PreparedStatement comando = con.prepareStatement("select * from ordemreserva")) {

            try (ResultSet rs = comando.executeQuery()) {

                List<OrdemReserva> lordens = new ArrayList<OrdemReserva>();

                while (rs.next()) {
                    OrdemReserva ordem = new OrdemReserva();

                    ordem.setId(rs.getInt("id"));
                    ordem.setStatus(StatusReserva.valueOf(rs.getString("status")));
                    ordem.setDataInicio(rs.getDate("data_inicio").toLocalDate());
                    ordem.setDataFim(rs.getDate("data_fim").toLocalDate());
                    Date dataDevolucao = rs.getDate("data_devolucao");

                    if (dataDevolucao != null) {
                        ordem.setDataDevolucao(dataDevolucao.toLocalDate());
                    } else {
                        ordem.setDataDevolucao(null);
                    }

                    PessoaDAO pessoaDAO = new PessoaDAO();

                    Cliente cliente = pessoaDAO.consultarCliente(rs.getInt("cliente_id"));
                    Usuario usuario = pessoaDAO.consultarUsuario(rs.getInt("usuario_id"));

                    ArmarioDAO armarioDAO = new ArmarioDAO();
                    Armario armarioConsulta = new Armario();

                    armarioConsulta.setId(rs.getInt("armario_id"));

                    Armario armario = armarioDAO.consultarById(armarioConsulta);

                    ordem.setCliente(cliente);
                    ordem.setUsuario(usuario);
                    ordem.setArmario(armario);

                    lordens.add(ordem);
                }




                return lordens;
            }
        }
    }

    private void encerrarReserva(OrdemReserva o, StatusReserva status) throws ClassNotFoundException, SQLException {

        try (Connection con = Conexao.getConexaoMySQL()) {

            con.setAutoCommit(false);

            try {

                int idArmario;
                Integer idClienteArmario;
                int idClienteReserva;
                String statusArmario;

                // Identifica o armario associado a reserva
                String sqlConsulta = "select armario_id from ordemreserva where id = ?";

                try (PreparedStatement comando = con.prepareStatement(sqlConsulta)) {

                    comando.setInt(1, o.getId());

                    try (ResultSet rs = comando.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Reserva nao encontrada.");
                        }

                        idArmario = rs.getInt("armario_id");
                    }
                }

                // Bloqueia e verifica o armario
                String sqlArmario = "select status, cliente_id from armarios where id = ? for update";

                try (PreparedStatement comando = con.prepareStatement(sqlArmario)) {

                    comando.setInt(1, idArmario);

                    try (ResultSet rs = comando.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Armario nao encontrado.");
                        }

                        statusArmario = rs.getString("status");

                        idClienteArmario = rs.getInt("cliente_id");

                        if (rs.wasNull()) {
                            idClienteArmario = null;
                        }
                    }
                }

                // Bloqueia e valida a reserva
                String sqlReserva = "select status, cliente_id, armario_id from ordemreserva where id = ? for update";

                try (PreparedStatement comando = con.prepareStatement(sqlReserva)) {

                    comando.setInt(1, o.getId());

                    try (ResultSet rs = comando.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Reserva nao encontrada.");
                        }

                        if (!StatusReserva.RESERVADO.name().equals(rs.getString("status"))) {
                            throw new SQLException("A reserva nao esta ativa.");
                        }

                        if (!StatusArmario.OCUPADO.name().equals(statusArmario) || idClienteArmario == null) {
                            throw new SQLException("Armario sem ocupacao valida.");
                        }

                        idClienteReserva = rs.getInt("cliente_id");

                        if (rs.getInt("armario_id") != idArmario
                                || idClienteReserva != idClienteArmario) {

                            throw new SQLException("Inconsistencia entre reserva e armario.");
                        }
                    }
                }

                // Verifica se existe outra reserva ativa para o armario
                String sqlVerificacao = "select id from ordemreserva "
                        + "where armario_id = ? and status = ? and id <> ? for update";

                try (PreparedStatement comando = con.prepareStatement(sqlVerificacao)) {

                    comando.setInt(1, idArmario);
                    comando.setString(2, StatusReserva.RESERVADO.name());
                    comando.setInt(3, o.getId());

                    try (ResultSet rs = comando.executeQuery()) {

                        if (rs.next()) {
                            throw new SQLException("O armario possui outra reserva ativa.");
                        }
                    }
                }

                LocalDate dataDevolucao = null;

                if (status == StatusReserva.FINALIZADO){
                    dataDevolucao = LocalDate.now();
                }

                // Encerra a reserva e registra a data de devolucao quando necessario
                String sqlEncerrar = "update ordemreserva set status = ?, data_devolucao = ? where id = ?";

                try (PreparedStatement comando = con.prepareStatement(sqlEncerrar)) {

                    comando.setString(1, status.name());

                    if (dataDevolucao != null) {
                        comando.setDate(2, Date.valueOf(dataDevolucao));
                    } else {
                        comando.setNull(2, Types.DATE);
                    }

                    comando.setInt(3, o.getId());

                    if (comando.executeUpdate() != 1) {
                        throw new SQLException("Nao foi possivel encerrar a reserva.");
                    }
                }

                // Libera o armario
                String sqlLiberar = "update armarios set status = ?, cliente_id = null where id = ?";

                try (PreparedStatement comando = con.prepareStatement(sqlLiberar)) {

                    comando.setString(1, StatusArmario.DISPONIVEL.name());
                    comando.setInt(2, idArmario);

                    if (comando.executeUpdate() != 1) {
                        throw new SQLException("Nao foi possivel liberar o armario.");
                    }
                }

                con.commit();

                o.setStatus(status);
                o.setDataDevolucao(dataDevolucao);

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

    public void finalizar(OrdemReserva o) throws ClassNotFoundException, SQLException {
        encerrarReserva(o, StatusReserva.FINALIZADO);
    }

    public void cancelar(OrdemReserva o) throws ClassNotFoundException, SQLException {
        encerrarReserva(o, StatusReserva.CANCELADO);
    }
}
