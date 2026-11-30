/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import DAO.OrdemReservaDAO;
import enums.StatusReserva;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import model.Armario;
import model.Cliente;
import model.OrdemReserva;
import model.Usuario;

/**
 *
 * @author pablo
 */
@WebServlet(name = "controller_ordemR", urlPatterns = {"/controller_ordemR"})
public class controller_ordemR extends HttpServlet{
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        
        try (PrintWriter out = response.getWriter()) {
            
            String op = request.getParameter("op");
            
            OrdemReservaDAO ordao = new OrdemReservaDAO();
            OrdemReserva ordem = new OrdemReserva();
            
            if ("CADASTRAR".equals(op)) {
                int idCliente = Integer.parseInt(request.getParameter("txtcliente"));
                int idArmario = Integer.parseInt(request.getParameter("txtarmario"));
                int idUsuario = Integer.parseInt(request.getParameter("txtusuario"));
                
                LocalDate dataInicio = LocalDate.parse(request.getParameter("txtdatainicio"));
                LocalDate dataFim = LocalDate.parse(request.getParameter("txtdatafim"));
                
                ordem.setCliente(new Cliente());
                ordem.getCliente().setId(idCliente);
                
                ordem.setArmario(new Armario());
                ordem.getArmario().setId(idArmario);
                
                ordem.setUsuario(new Usuario());
                ordem.getUsuario().setId(idUsuario);
                
                ordem.setDataInicio(dataInicio);
                ordem.setDataFim(dataFim);
                
                ordem.setStatus(StatusReserva.RESERVADO);
                
            try {
                    
                ordao.cadastrar(ordem);
                
                request.setAttribute("mensagem", "Reserva cadastrada com sucesso!");
                request.getRequestDispatcher("resultado.jsp").forward(request, response);
                
            } catch (ClassNotFoundException | SQLException e) {
                
                request.setAttribute("erro", e.getMessage());
                request.getRequestDispatcher("erro.jsp").forward(request, response);
                
                }
            }
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }
}
