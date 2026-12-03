<%@page contentType="text/html" pageEncoding="UTF-8"%>
<% String ativa = request.getParameter("paginaAtiva"); %>
<header class="cabecalho">
    <div class="cabecalho-interno">
        <a class="logo-buckster" href="${pageContext.request.contextPath}/controller_ordemR?op=CONSULTARTODOS"><span>Buck</span>ster</a>
        <nav class="navegacao" aria-label="Menu principal">
            <a class="<%= "reservas".equals(ativa) ? "ativo" : "" %>" href="${pageContext.request.contextPath}/controller_ordemR?op=CONSULTARTODOS">Reservas</a>
            <a class="<%= "clientes".equals(ativa) ? "ativo" : "" %>" href="${pageContext.request.contextPath}/controller_pessoa?op=CONSULTARTODOS&amp;tipo=CLIENTE">Clientes</a>
            <a class="<%= "usuarios".equals(ativa) ? "ativo" : "" %>" href="${pageContext.request.contextPath}/controller_pessoa?op=CONSULTARTODOS&amp;tipo=USUARIO">Usuários</a>
            <a class="<%= "armarios".equals(ativa) ? "ativo" : "" %>" href="${pageContext.request.contextPath}/controller_armario?op=CONSULTARTODOS">Armários</a>
        </nav>
        <form method="post" action="${pageContext.request.contextPath}/controller_login">
            <input type="hidden" name="op" value="LOGOUT">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <button class="botao-secundario" type="submit">Sair</button>
        </form>
    </div>
</header>
