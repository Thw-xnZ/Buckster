<%@page import="java.util.List"%>
<%@page import="model.Usuario"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Usuários</title>
    </head>
    <body>
        <h1>Todos os Usuários</h1>
        <a href="cadastrar_usuario.jsp">Novo usuário</a>
        <br><br>
        <%List<Usuario> lusu = (List<Usuario>) request.getAttribute("lusu");%>
        <table border="1">
            <tr>
                <th>ID</th>
                <th>Nome</th>
                <th>E-mail</th>
                <th>Login</th>
                <th>Remover</th>
                <th>Editar</th>
            </tr>
            <%for (Usuario u : lusu) {%>
            <tr>
                <td><%=u.getId()%></td>
                <td><%=u.getNome()%></td>
                <td><%=u.getEmail()%></td>
                <td><%=u.getLogin()%></td>
                <td align="center"><a href="controller_pessoa?op=EXCLUIR&tipo=USUARIO&txtid=<%=u.getId()%>"><img src="images/lixeira01.png" width="25" height="25"></a></td>
                <td align="center"><a href="editar_usuario.jsp?txtid=<%=u.getId()%>&txtnome=<%=u.getNome()%>&txtemail=<%=u.getEmail()%>&txtlogin=<%=u.getLogin()%>"><img src="images/editar01.png" width="25" height="25"></a></td>
            </tr>
            <%}%>
        </table>
    </body>
</html>
