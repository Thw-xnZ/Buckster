<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Cadastrar Cliente</title>
    </head>
    <body>
        <h1>Cadastrar Cliente</h1>
        <form action="controller_pessoa" method="post">
            <input type="hidden" name="op" value="CADASTRAR">
            <input type="hidden" name="tipo" value="CLIENTE">

            Nome: <input type="text" name="txtnome"><br><br>
            Curso: <input type="text" name="txtcurso"><br><br>
            Telefone: <input type="text" name="txttelefone"><br><br>

            <input type="submit" value="Cadastrar">
            <a href="controller_pessoa?op=CONSULTARTODOS&tipo=CLIENTE">Voltar</a>
        </form>
    </body>
</html>
