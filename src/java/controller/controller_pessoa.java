package controller;

import DAO.PessoaDAO;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Cliente;
import model.Pessoa;
import model.Usuario;

@WebServlet(name = "controller_pessoa", urlPatterns = {"/controller_pessoa"})
public class controller_pessoa extends HttpServlet {

    protected void processRequest(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String op = request.getParameter("op");
        String tipo = request.getParameter("tipo");

        PessoaDAO pdao = new PessoaDAO();

        try {

               if ("CADASTRAR".equals(op)) {

                Pessoa pessoa;

                if ("USUARIO".equals(tipo)) {

                    Usuario usuario = new Usuario();

                    usuario.setEmail(request.getParameter("txtemail"));
                    usuario.setLogin(request.getParameter("txtlogin"));
                    usuario.setSenha(request.getParameter("txtsenha"));

                    pessoa = usuario;

                } else {

                    Cliente cliente = new Cliente();

                    cliente.setCurso(request.getParameter("txtcurso"));
                    cliente.setTelefone(request.getParameter("txttelefone"));

                    pessoa = cliente;
                }

                pessoa.setNome(request.getParameter("txtnome"));

                pdao.cadastrar(pessoa);

                request.setAttribute("mensagem",
                        "Cadastro realizado com sucesso!");

                request.getRequestDispatcher("resultado.jsp")
                        .forward(request, response);
            }

          
            else if ("CONSULTAR".equals(op)) {

                int id = Integer.parseInt(
                        request.getParameter("txtid"));

                Pessoa pessoa;

                if ("USUARIO".equals(tipo)) {

                    pessoa = pdao.consultarUsuario(id);

                } else {

                    pessoa = pdao.consultarCliente(id);
                }

                request.setAttribute("pessoa", pessoa);

                request.getRequestDispatcher("consultaPessoa.jsp")
                        .forward(request, response);
            }

            
            else if ("ATUALIZAR".equals(op)) {

                Pessoa pessoa;

                if ("USUARIO".equals(tipo)) {

                    Usuario usuario = new Usuario();

                    usuario.setEmail(request.getParameter("txtemail"));
                    usuario.setLogin(request.getParameter("txtlogin"));
                    usuario.setSenha(request.getParameter("txtsenha"));

                    pessoa = usuario;

                } else {

                    Cliente cliente = new Cliente();

                    cliente.setCurso(request.getParameter("txtcurso"));
                    cliente.setTelefone(request.getParameter("txttelefone"));

                    pessoa = cliente;
                }

                pessoa.setId(
                        Integer.parseInt(request.getParameter("txtid")));

                pessoa.setNome(
                        request.getParameter("txtnome"));

                pdao.atualizar(pessoa);

                request.setAttribute("mensagem",
                        "Registro atualizado com sucesso!");

                request.getRequestDispatcher("resultado.jsp")
                        .forward(request, response);
            }

         
            else if ("EXCLUIR".equals(op)) {

                Pessoa pessoa;

                if ("USUARIO".equals(tipo)) {

                    pessoa = new Usuario();

                } else {

                    pessoa = new Cliente();
                }

                pessoa.setId(
                        Integer.parseInt(request.getParameter("txtid")));

                pdao.excluir(pessoa);

                request.setAttribute("mensagem",
                        "Registro excluído com sucesso!");

                request.getRequestDispatcher("resultado.jsp")
                        .forward(request, response);
            }

            else if ("CONSULTARTODOS".equals(op)) {

                if ("USUARIO".equals(tipo)) {
                    request.setAttribute("lusu", pdao.consultarTodosUsuarios());
                    request.getRequestDispatcher("usuarios.jsp").forward(request, response);
                } else {
                    request.setAttribute("lcli", pdao.consultarTodosClientes());
                    request.getRequestDispatcher("clientes.jsp").forward(request, response);
                }
            }

        } catch (ClassNotFoundException | SQLException e) {

            request.setAttribute("erro", e.getMessage());

            request.getRequestDispatcher("erro.jsp")
                    .forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        processRequest(request, response);
    }
}
