package controller;

import DAO.ArmarioDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import model.Armario;
import model.Usuario;
import util.CsrfUtil;

@WebServlet(name="controller_armario", urlPatterns={"/controller_armario"})
public class controller_armario extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(controller_armario.class.getName());
    private static final String LISTA = "/controller_armario?op=CONSULTARTODOS";

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"CONSULTARTODOS".equals(req.getParameter("op"))) { resp.sendError(405); return; }
        HttpSession sessao = req.getSession(false);
        if (sessao == null || !(sessao.getAttribute("usuarioLogado") instanceof Usuario)) { resp.sendRedirect(req.getContextPath()+"/login.jsp"); return; }
        try {
            req.setAttribute("larm", new ArmarioDAO().consultarTodos());
        } catch (SQLException | ClassNotFoundException ex) {
            LOG.warning("Falha na consulta de armários.");
            req.setAttribute("falhaConsulta", true);
        }
        req.getRequestDispatcher("/armarios.jsp").forward(req, resp);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession sessao = req.getSession(false);
        if (sessao == null || !(sessao.getAttribute("usuarioLogado") instanceof Usuario) || !CsrfUtil.validar(sessao, req.getParameter("csrfToken"))) { resp.sendError(403); return; }
        String op = req.getParameter("op");
        if (!"CADASTRAR".equals(op) && !"ATUALIZAR".equals(op) && !"EXCLUIR".equals(op)) { resp.sendError(400); return; }
        String mensagem;
        String tipo = "SUCESSO";
        try {
            Armario c = new Armario();
            if (!"CADASTRAR".equals(op)) {
                int id = Integer.parseInt(req.getParameter("txtid"));
                if (id <= 0) throw new IllegalArgumentException("Identificador inválido.");
                c.setId(id);
            }
            if (!"EXCLUIR".equals(op)) {
                c.setCodigo(campo(req, "txtcodigo", 20, true, "Código"));
                c.setDescricao(campo(req, "txtdescricao", 255, true, "Descrição"));
            }
            ArmarioDAO dao = new ArmarioDAO();
            switch (op) {
                case "CADASTRAR": dao.cadastrar(c); mensagem = "Armário cadastrado com sucesso!"; break;
                case "ATUALIZAR": dao.atualizar(c); mensagem = "Armário atualizado com sucesso!"; break;
                default: dao.deletar(c); mensagem = "Armário excluído com sucesso!";
            }
        } catch (NumberFormatException ex) {
            tipo = "ERRO"; mensagem = "Identificador inválido.";
        } catch (IllegalArgumentException ex) {
            tipo = "ERRO"; mensagem = ex.getMessage();
        } catch (SQLException ex) {
            tipo = "ERRO";
            if ("EXCLUIR".equals(op) && "O armario possui ocupacao ou vinculo com cliente.".equals(ex.getMessage())) {
                mensagem = "Não é possível excluir um armário ocupado ou vinculado a cliente.";
            } else if ("EXCLUIR".equals(op) && "O armario possui historico de reservas.".equals(ex.getMessage())) {
                mensagem = "Não é possível excluir um armário com histórico de reservas.";
            } else if (ex.getErrorCode() == 1062 && !"EXCLUIR".equals(op)) {
                mensagem = "Já existe um armário com esse código.";
            } else {
                mensagem = "Não foi possível concluir a operação. Confira os dados e tente novamente.";
            }
            LOG.warning("Falha SQL na operação de armário.");
        } catch (ClassNotFoundException ex) {
            tipo = "ERRO"; mensagem = "Não foi possível concluir a operação.";
            LOG.warning("Driver de banco indisponível.");
        }
        sessao.setAttribute("mensagemTipo", tipo);
        sessao.setAttribute("mensagemTexto", mensagem);
        resp.sendRedirect(req.getContextPath() + LISTA);
    }

    private String campo(HttpServletRequest req, String chave, int limite, boolean obrigatorio, String rotulo) {
        String valor = req.getParameter(chave);
        valor = valor == null ? "" : valor.trim();
        if ((obrigatorio && valor.isEmpty()) || valor.length() > limite) throw new IllegalArgumentException(rotulo + " inválido (máximo de " + limite + " caracteres).");
        return valor;
    }
}
