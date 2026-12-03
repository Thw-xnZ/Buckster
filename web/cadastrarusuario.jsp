<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Cadastrar Usuário</title>
    </head>
    <body>
        <h1>Cadastrar Usuário</h1>
        <form action="controller_pessoa" method="post">
            <input type="hidden" name="op" value="CADASTRAR">
            <input type="hidden" name="tipo" value="USUARIO">

            Nome: <input type="text" name="txtnome"><br><br>
            E-mail: <input type="text" name="txtemail"><br><br>
            Login: <input type="text" name="txtlogin"><br><br>
            Senha: <input type="password" name="txtsenha"><br><br>

            <input type="submit" value="Cadastrar">
            <a href="controller_pessoa?op=CONSULTARTODOS&tipo=USUARIO">Voltar</a>
        </form>
    </body>
</html>
