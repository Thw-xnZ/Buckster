package controller;

import DAO.ArmarioDAO;
import DAO.OrdemReservaDAO;
import DAO.PessoaDAO;
import enums.StatusReserva;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.DateTimeException;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import model.*;
import util.CsrfUtil;

@WebServlet(name = "controller_ordemR", urlPatterns = {"/controller_ordemR"})
public class controller_ordemR extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(controller_ordemR.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (usuario(request) == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        String op = request.getParameter("op");
        if (op != null && !"CONSULTARTODOS".equals(op)) {
            response.sendError(405);
            return;
        }
        try {
            request.setAttribute("larm", new ArmarioDAO().consultarTodos());
            request.setAttribute("lcli", new PessoaDAO().consultarTodosClientes());
            request.setAttribute("lordens", new OrdemReservaDAO().consultarTodos());
        } catch (SQLException | ClassNotFoundException ex) {
            LOG.warning("Falha na consulta de reservas.");
            request.setAttribute("falhaConsulta", true);
        }
        request.getRequestDispatcher("/reservas.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        request.setCharacterEncoding("UTF-8");
        Usuario usuario = usuario(request);
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        HttpSession sessao = request.getSession(false);
        if (!CsrfUtil.validar(sessao, request.getParameter("csrfToken"))) {
            response.sendError(403);
            return;
        }
        String op = request.getParameter("op");
        if (op == null) { response.sendError(400); return; }
        String mensagem;
        String tipo = "SUCESSO";
        try {
            OrdemReservaDAO dao = new OrdemReservaDAO();
            OrdemReserva ordem = new OrdemReserva();
            switch (op) {
                case "CADASTRAR":
                    Cliente cliente = new Cliente();
                    cliente.setId(id(request, "txtcliente"));
                    Armario armario = new Armario();
                    armario.setId(id(request, "txtarmario"));
                    ordem.setCliente(cliente);
                    ordem.setArmario(armario);
                    ordem.setUsuario(usuario);
                    ordem.setStatus(StatusReserva.RESERVADO);
                    ordem.setDataInicio(LocalDate.now());
                    ordem.setDataFim(data(request));
                    dao.cadastrar(ordem);
                    mensagem = "Reserva cadastrada com sucesso.";
                    break;
                case "ATUALIZAR":
                    ordem.setId(id(request, "txtid"));
                    ordem.setDataFim(data(request));
                    dao.atualizar(ordem);
                    mensagem = "Data final atualizada com sucesso.";
                    break;
                case "FINALIZAR":
                    ordem.setId(id(request, "txtid"));
                    dao.finalizar(ordem);
                    mensagem = "Reserva finalizada com sucesso.";
                    break;
                case "CANCELAR":
                    ordem.setId(id(request, "txtid"));
                    dao.cancelar(ordem);
                    mensagem = "Reserva cancelada com sucesso.";
                    break;
                default: response.sendError(400); return;
            }
        } catch (IllegalArgumentException | DateTimeException ex) {
            tipo = "ERRO";
            mensagem = "Confira os campos e a data final da reserva.";
        } catch (SQLException | ClassNotFoundException ex) {
            tipo = "ERRO";
            mensagem = "Não foi possível concluir a operação. Confira a disponibilidade e os dados da reserva.";
            LOG.warning("Operação de reserva recusada ou indisponível.");
        }
        sessao.setAttribute("mensagemTipo", tipo);
        sessao.setAttribute("mensagemTexto", mensagem);
        response.sendRedirect(request.getContextPath() + "/controller_ordemR?op=CONSULTARTODOS");
    }

    private Usuario usuario(HttpServletRequest request) {
        HttpSession sessao = request.getSession(false);
        Object valor = sessao == null ? null : sessao.getAttribute("usuarioLogado");
        return valor instanceof Usuario ? (Usuario) valor : null;
    }
    private int id(HttpServletRequest request, String campo) {
        int valor = Integer.parseInt(request.getParameter(campo));
        if (valor <= 0) throw new IllegalArgumentException();
        return valor;
    }
    private LocalDate data(HttpServletRequest request) {
        String valor = request.getParameter("txtdatafim");
        if (valor == null) throw new IllegalArgumentException();
        return LocalDate.parse(valor);
    }
}
