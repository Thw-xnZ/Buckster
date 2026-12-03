package controller;

import DAO.PessoaDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import model.Cliente;
import model.Usuario;
import util.CsrfUtil;
import util.SenhaUtil;
import util.SessoesUtil;

@WebServlet(name="controller_pessoa", urlPatterns={"/controller_pessoa"})
public class controller_pessoa extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(controller_pessoa.class.getName());
    private static final String LISTA = "/controller_pessoa?op=CONSULTARTODOS&tipo=CLIENTE";

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"CONSULTARTODOS".equals(req.getParameter("op"))) { resp.sendError(405); return; }
        String tipo = req.getParameter("tipo");
        if (!"CLIENTE".equals(tipo) && !"USUARIO".equals(tipo)) { resp.sendError(400); return; }
        try {
            PessoaDAO dao = new PessoaDAO();
            if ("CLIENTE".equals(tipo)) req.setAttribute("lcli", dao.consultarTodosClientes());
            else req.setAttribute("lusu", dao.consultarTodosUsuarios());
        } catch (SQLException | ClassNotFoundException ex) {
            LOG.warning("Falha na consulta de pessoas.");

            req.setAttribute("falhaConsulta", true);
        }
        req.getRequestDispatcher("CLIENTE".equals(tipo) ? "/clientes.jsp" : "/usuarios.jsp").forward(req, resp);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession sessao = req.getSession(false);
        if (sessao == null || !(sessao.getAttribute("usuarioLogado") instanceof Usuario) || !CsrfUtil.validar(sessao, req.getParameter("csrfToken"))) { resp.sendError(403); return; }
        if ("USUARIO".equals(req.getParameter("tipo"))) { operarUsuario(req, resp, sessao); return; }
        if (!"CLIENTE".equals(req.getParameter("tipo"))) { resp.sendError(400); return; }
        String op = req.getParameter("op");
        if (!"CADASTRAR".equals(op) && !"ATUALIZAR".equals(op) && !"EXCLUIR".equals(op)) { resp.sendError(400); return; }
        String mensagem;
        String tipo = "SUCESSO";
        try {
            Cliente c = new Cliente();
            if (!"CADASTRAR".equals(op)) {
                int id = Integer.parseInt(req.getParameter("txtid"));
                if (id <= 0) throw new IllegalArgumentException("Identificador inválido.");
                c.setId(id);
            }
            if (!"EXCLUIR".equals(op)) {
                c.setNome(campo(req, "txtnome", 100, true, "Nome"));
                c.setCurso(campo(req, "txtcurso", 100, false, "Curso"));
                c.setTelefone(campo(req, "txttelefone", 20, false, "Telefone"));
            }
            PessoaDAO dao = new PessoaDAO();
            switch (op) {
                case "CADASTRAR": dao.cadastrar(c); mensagem = "Cliente cadastrado com sucesso!"; break;
                case "ATUALIZAR": dao.atualizar(c); mensagem = "Cliente atualizado com sucesso!"; break;
                default: dao.excluir(c); mensagem = "Cliente excluído com sucesso!";
            }
        } catch (NumberFormatException ex) {
            tipo = "ERRO"; mensagem = "Identificador inválido.";
        } catch (IllegalArgumentException ex) {
            tipo = "ERRO"; mensagem = ex.getMessage();
        } catch (SQLException ex) {
            tipo = "ERRO";
            mensagem = "EXCLUIR".equals(op) && "23000".equals(ex.getSQLState()) ? "Não é possível excluir um cliente vinculado a armários ou reservas." : "Não foi possível concluir a operação. Confira os dados e tente novamente.";
            LOG.warning("Falha SQL na operação de cliente.");
        } catch (ClassNotFoundException ex) {
            tipo = "ERRO"; mensagem = "Não foi possível concluir a operação.";
            LOG.warning("Driver de banco indisponível.");
        }
        sessao.setAttribute("mensagemTipo", tipo);
        sessao.setAttribute("mensagemTexto", mensagem);
        resp.sendRedirect(req.getContextPath() + LISTA);
    }

    private synchronized void operarUsuario(HttpServletRequest req, HttpServletResponse resp, HttpSession sessao) throws IOException {
        String op = req.getParameter("op");
        if (!"CADASTRAR".equals(op) && !"ATUALIZAR".equals(op) && !"EXCLUIR".equals(op)) { resp.sendError(400); return; }
        Usuario atual = (Usuario) sessao.getAttribute("usuarioLogado");
        String tipo = "SUCESSO", mensagem;
        boolean sair = false;
        try {
            PessoaDAO dao = new PessoaDAO();
            Usuario u = new Usuario();
            if (!"CADASTRAR".equals(op)) {
                u.setId(Integer.parseInt(req.getParameter("txtid")));
                if (u.getId() <= 0) throw new IllegalArgumentException("Identificador inválido.");
            }
            if ("EXCLUIR".equals(op)) {
                if (u.getId() == atual.getId()) throw new IllegalArgumentException("Não é possível excluir o próprio usuário.");
                dao.excluir(u);
                SessoesUtil.revogar(u.getId());
                mensagem = "Usuário excluído com sucesso!";
            } else {
                u.setNome(campo(req, "txtnome", 100, true, "Nome"));
                u.setEmail(campo(req, "txtemail", 150, true, "E-mail"));
                if (!u.getEmail().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException("E-mail inválido.");
                u.setLogin(campo(req, "txtlogin", 50, true, "Login"));
                String senha = req.getParameter("txtsenha");
                if ("CADASTRAR".equals(op) || (senha != null && !senha.isEmpty())) SenhaUtil.validarNovaSenha(senha);
                u.setSenha(senha);
                if ("CADASTRAR".equals(op)) { dao.cadastrar(u); mensagem = "Usuário cadastrado com sucesso!"; }
                else { dao.atualizar(u); SessoesUtil.revogar(u.getId()); mensagem = "Usuário atualizado com sucesso!"; sair = u.getId() == atual.getId(); }
            }
        } catch (NumberFormatException ex) { tipo = "ERRO"; mensagem = "Identificador inválido."; }
        catch (IllegalArgumentException ex) { tipo = "ERRO"; mensagem = ex.getMessage(); }
        catch (SQLException ex) { tipo = "ERRO"; mensagem = "45000".equals(ex.getSQLState()) && "EXCLUIR".equals(op) ? "Não é possível excluir o último usuário." : "23000".equals(ex.getSQLState()) ? ("EXCLUIR".equals(op) ? "Usuário vinculado a reservas ou operação não permitida." : "E-mail ou login já utilizado.") : "Não foi possível concluir a operação."; LOG.warning("Falha SQL na operação de usuário."); }
        catch (ClassNotFoundException ex) { tipo = "ERRO"; mensagem = "Não foi possível concluir a operação."; }
        if (sair) { sessao.invalidate(); sessao = req.getSession(true); CsrfUtil.obterToken(sessao); }
        sessao.setAttribute("mensagemTipo", tipo); sessao.setAttribute("mensagemTexto", mensagem);
        resp.sendRedirect(req.getContextPath() + (sair ? "/login.jsp" : "/controller_pessoa?op=CONSULTARTODOS&tipo=USUARIO"));
    }

    private String campo(HttpServletRequest req, String chave, int limite, boolean obrigatorio, String rotulo) {
        String valor = req.getParameter(chave);
        valor = valor == null ? "" : valor.trim();
        if ((obrigatorio && valor.isEmpty()) || valor.length() > limite) throw new IllegalArgumentException(rotulo + " inválido (máximo de " + limite + " caracteres).");
        return valor;
    }
}
