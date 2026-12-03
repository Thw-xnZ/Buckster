<%@page import="java.util.List"%>
<%@page import="model.Cliente"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Clientes</title>
    </head>
    <body>
        <h1>Todos os Clientes</h1>
        <a href="cadastrar_cliente.jsp">Novo cliente</a>
        <br><br>
        <%List<Cliente> lcli = (List<Cliente>) request.getAttribute("lcli");%>
        <table border="1">
            <tr>
                <th>ID</th>
                <th>Nome</th>
                <th>Curso</th>
                <th>Telefone</th>
                <th>Remover</th>
                <th>Editar</th>
            </tr>
            <%for (Cliente c : lcli) {%>
            <tr>
                <td><%=c.getId()%></td>
                <td><%=c.getNome()%></td>
                <td><%=c.getCurso()%></td>
                <td><%=c.getTelefone()%></td>
                <td align="center"><a href="controller_pessoa?op=EXCLUIR&tipo=CLIENTE&txtid=<%=c.getId()%>"><img src="images/lixeira01.png" width="25" height="25"></a></td>
                <td align="center"><a href="editar_cliente.jsp?txtid=<%=c.getId()%>&txtnome=<%=c.getNome()%>&txtcurso=<%=c.getCurso()%>&txttelefone=<%=c.getTelefone()%>"><img src="images/editar01.png" width="25" height="25"></a></td>
            </tr>
            <%}%>
        </table>
    </body>
</html>
