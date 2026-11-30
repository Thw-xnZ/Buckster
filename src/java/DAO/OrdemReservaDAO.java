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
            con.rollback();
            throw e;
        }
    }
}
    
    public void deletar(OrdemReserva o) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexaoMySQL();
        
        PreparedStatement comando = con.prepareStatement("delete from ordemreserva where id = ?");
        
        comando.setInt(1, o.getId());
        
        comando.executeUpdate();
        
        comando.close();
        con.close();
    }
    
    public void atualizar(OrdemReserva o) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexaoMySQL();
        
        PreparedStatement comando = con.prepareStatement("update ordemreserva set cliente_id = ?, armario_id = ?, usuario_id = ?, status = ?, data_inicio = ?, data_fim = ? where id = ?");
        
        comando.setInt(1, o.getCliente().getId());
        comando.setInt(2, o.getArmario().getId());
        comando.setInt(3, o.getUsuario().getId());
        comando.setString(4, o.getStatus().name());
        comando.setDate(5, Date.valueOf(o.getDataInicio()));
        comando.setDate(6, Date.valueOf(o.getDataFim()));
        comando.setInt(7, o.getId());
        
        comando.executeUpdate();
        
        comando.close();
        con.close();
    }
    
    public OrdemReserva consultarById(OrdemReserva o) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexaoMySQL();
        
        PreparedStatement comando = con.prepareStatement("select * from ordemreserva where id = ?");
        
        comando.setInt(1, o.getId());
        
        ResultSet rs = comando.executeQuery();
        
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
            
            rs.close();
            comando.close();
            con.close();
            
            return ordem;
        }
        
        rs.close();
        comando.close();
        con.close();
        
        return null;
    }
    
    
    
    public List<OrdemReserva> consultarTodos() throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexaoMySQL();
        
        PreparedStatement comando = con.prepareStatement("select * from ordemreserva");
        
        ResultSet rs = comando.executeQuery();
        
        List<OrdemReserva> lordens = new ArrayList<OrdemReserva>();
        
        while (rs.next()) {
            OrdemReserva ordem = new OrdemReserva();
            
            ordem.setId(rs.getInt("id"));
            ordem.setStatus(StatusReserva.valueOf(rs.getString("status")));
            ordem.setDataInicio(rs.getDate("data_inicio").toLocalDate());
            ordem.setDataFim(rs.getDate("data_fim").toLocalDate());
            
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
        
        rs.close();
        comando.close();
        con.close();
        
        return lordens;
    }
    
    public void finalizar(OrdemReserva o) throws ClassNotFoundException, SQLException {
        
    }
}
