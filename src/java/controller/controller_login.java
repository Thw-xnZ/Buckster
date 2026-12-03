/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import DAO.PessoaDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Usuario;
import util.CsrfUtil;
import util.LimiteLogin;
import util.SessoesUtil;

/**
 *
 * @author pablo
 */
@WebServlet(name = "controller_login", urlPatterns = {"/controller_login"})
public class controller_login extends HttpServlet {

    private static final Logger LOGGER =
            Logger.getLogger(controller_login.class.getName());

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sessao = request.getSession(false);

        if (sessao != null
                && sessao.getAttribute("usuarioLogado") instanceof Usuario) {

            response.sendRedirect(
                    request.getContextPath() + "/controller_ordemR?op=CONSULTARTODOS");

        } else {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String op = request.getParameter("op");

        if ("LOGIN".equals(op)) {

            autenticar(request, response);

        } else if ("LOGOUT".equals(op)) {

            encerrarSessao(request, response);

        } else {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void autenticar(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("txtemail");
        String senha = request.getParameter("txtsenha");

        String ip = request.getRemoteAddr();
        if (!LimiteLogin.permitido(ip, email)) {
            encaminharMensagem(request, response, "Não foi possível autenticar. Aguarde alguns minutos e tente novamente.");
            return;
        }
        try {

            PessoaDAO pdao = new PessoaDAO();

            Usuario usuario = pdao.autenticar(email, senha);

            if (usuario == null) {
                LimiteLogin.falha(ip, email);

                encaminharMensagem(request, response,
                        "E-mail ou senha inválidos.");

                return;
            }

            // Invalida a sessao anterior
            HttpSession sessaoAnterior = request.getSession(false);

            if (sessaoAnterior != null) {
                sessaoAnterior.invalidate();
            }

            // Garante que nenhuma credencial seja mantida
            usuario.setSenha(null);

            // Cria uma nova sessao autenticada
            HttpSession sessao = request.getSession(true);

            sessao.setAttribute("usuarioLogado", usuario);
            SessoesUtil.registrar(sessao, usuario);
            LimiteLogin.sucesso(ip, email);
            CsrfUtil.renovarToken(sessao);

            // Tempo de inatividade: 30 minutos
            sessao.setMaxInactiveInterval(30 * 60);

            response.sendRedirect(
                    request.getContextPath() + "/controller_ordemR?op=CONSULTARTODOS");

        } catch (ClassNotFoundException | SQLException ex) {

            LOGGER.log(Level.SEVERE,
                    "Falha técnica durante a autenticação.");

            encaminharMensagem(request, response,
                    "Não foi possível realizar o login. "
                    + "Tente novamente.");
        }
    }

    private void encerrarSessao(HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        HttpSession sessao = request.getSession(false);

        if (sessao != null) {
            sessao.invalidate();
        }

        response.sendRedirect(
                request.getContextPath() + "/login.jsp");
    }

    private void encaminharMensagem(HttpServletRequest request,
            HttpServletResponse response, String mensagem)
            throws IOException {

        HttpSession sessao = request.getSession(true);

        sessao.setAttribute("mensagemTipo", "ERRO");
        sessao.setAttribute("mensagemTexto", mensagem);

        response.sendRedirect(
                request.getContextPath() + "/login.jsp");
    }
}
