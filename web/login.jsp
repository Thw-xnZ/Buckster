<%-- 
    Document   : login
    Created on : 29 de nov. de 2026, 19:21:34
    Author     : pablo
--%>


<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html lang="pt-BR">

    <head>
        <meta charset="UTF-8">

        <meta name="viewport"
              content="width=device-width, initial-scale=1.0">

        <title>Buckster | Login</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/CSS/estilo.css">
    </head>

    <body class="pagina-login">

        <main class="container-login">

            <h1 class="logo-buckster">
                <span>Buck</span>ster
            </h1>

            <form class="form-login"
                  action="${pageContext.request.contextPath}/controller_login"
                  method="POST">

                <input type="hidden"
                       name="op"
                       value="LOGIN">

                <input type="hidden"
                       name="csrfToken"
                       value="${sessionScope.csrfToken}">

                <div class="campo-formulario">

                    <label for="email">E-mail</label>

                    <input type="email"
                           id="email"
                           name="txtemail"
                           placeholder="seu.email@exemplo.com"
                           autocomplete="username"
                           maxlength="150"
                           required>

                </div>

                <div class="campo-formulario">

                    <label for="senha">Senha</label>

                    <input type="password"
                           id="senha"
                           name="txtsenha"
                           placeholder="Digite sua senha"
                           autocomplete="current-password"
                           required>

                </div>

                <button type="submit"
                        class="botao-primario">

                    Entrar

                </button>

            </form>

        </main>

    </body>
</html>
