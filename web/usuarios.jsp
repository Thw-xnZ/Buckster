<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*,model.Usuario,util.HtmlUtil"%>
<%
    if (request.getAttribute("lusu") == null && request.getAttribute("falhaConsulta") == null) {
        response.sendRedirect(request.getContextPath() + "/controller_pessoa?op=CONSULTARTODOS&tipo=USUARIO"); return;
    }
    Usuario atual = (Usuario) session.getAttribute("usuarioLogado");
    boolean falha = Boolean.TRUE.equals(request.getAttribute("falhaConsulta"));
    List<Usuario> usuarios = falha ? Collections.emptyList() : (List<Usuario>) request.getAttribute("lusu");
%>
<!DOCTYPE html>
<html lang="pt-BR"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Buckster | Usuários</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/estilo.css">
<script defer src="${pageContext.request.contextPath}/js/modais.js"></script>
<script defer src="${pageContext.request.contextPath}/js/usuarios.js"></script></head><body>
<jsp:include page="/includes/menu.jsp"><jsp:param name="paginaAtiva" value="usuarios"/></jsp:include>
<main class="painel"><div class="painel-topo"><h1>Usuários</h1><button type="button" class="botao-primario" data-abrir="novoUsuario" <%= falha ? "disabled" : "" %>>+ Cadastrar Usuário</button></div>
<% if (falha) { %><p class="aviso" role="alert">Não foi possível carregar os usuarios.</p><% } %>
<div class="filtros"><input id="buscaUsuários" type="search" aria-label="Pesquisar usuarios" placeholder="Pesquisar por ID, nome, e-mail ou login..."></div>
<div class="tabela-area"><table class="tabela" id="tabelaUsuários"><thead><tr><th>ID</th><th>Nome</th><th>E-mail</th><th>Login</th><th>Ações</th></tr></thead><tbody>
<% for (Usuario c : usuarios) { %>
<tr data-usuario><td><%= c.getId() %></td><td><%= HtmlUtil.escapar(c.getNome()) %></td><td><%= HtmlUtil.escapar(c.getEmail()) %></td><td><%= HtmlUtil.escapar(c.getLogin()) %></td><td><div class="acoes"><button type="button" class="botao-secundario" data-abrir="editar<%= c.getId() %>">Editar</button><button type="button" class="botao-perigo" <%= c.getId() == atual.getId() || usuarios.size() <= 1 ? "disabled" : "" %> data-abrir="excluir<%= c.getId() %>">Excluir</button></div></td></tr>
<% } if (usuarios.isEmpty() && !falha) { %><tr><td colspan="5">Nenhum usuario cadastrado.</td></tr><% } %>
</tbody></table></div><p id="semResultados" hidden>Nenhum usuario encontrado.</p></main>
<dialog class="dialogo" id="novoUsuario" aria-label="Cadastrar usuario"><h2>Cadastrar Usuário</h2><form method="post" action="${pageContext.request.contextPath}/controller_pessoa"><input type="hidden" name="tipo" value="USUARIO"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><input type="hidden" name="op" value="CADASTRAR"><div class="campo-formulario"><label>Nome<input name="txtnome" type="text" maxlength="100" required ></label></div><div class="campo-formulario"><label>E-mail<input name="txtemail" type="email" maxlength="150" required></label></div><div class="campo-formulario"><label>Login<input name="txtlogin" type="text" maxlength="50" required ></label></div><div class="campo-formulario"><label>Senha<input name="txtsenha" type="password" autocomplete="new-password" required></label></div><div class="acoes"><button type="button" class="botao-secundario" data-fechar>Voltar</button><button type="submit" class="botao-primario">Salvar</button></div></form></dialog>
<% for (Usuario c : usuarios) { %>
<dialog class="dialogo" id="editar<%= c.getId() %>" aria-label="Editar usuario"><h2>Editar Usuário</h2><form method="post" action="${pageContext.request.contextPath}/controller_pessoa"><input type="hidden" name="tipo" value="USUARIO"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><input type="hidden" name="op" value="ATUALIZAR"><input type="hidden" name="txtid" value="<%= c.getId() %>"><div class="campo-formulario"><label>Nome<input name="txtnome" type="text" maxlength="100" required value="<%= HtmlUtil.escapar(c.getNome()) %>"></label></div><div class="campo-formulario"><label>E-mail<input name="txtemail" type="email" maxlength="150" required value="<%= HtmlUtil.escapar(c.getEmail()) %>"></label></div><div class="campo-formulario"><label>Login<input name="txtlogin" type="text" maxlength="50" required value="<%= HtmlUtil.escapar(c.getLogin()) %>"></label></div><div class="campo-formulario"><label>Senha<input name="txtsenha" type="password" autocomplete="new-password" placeholder="Em branco mantém a senha atual"></label></div><div class="acoes"><button type="button" class="botao-secundario" data-fechar>Voltar</button><button type="submit" class="botao-primario">Salvar</button></div></form></dialog>
<dialog class="dialogo" id="excluir<%= c.getId() %>" aria-label="Excluir usuario"><h2>Excluir Usuário</h2><p>Confirma a exclusão de <strong><%= HtmlUtil.escapar(c.getNome()) %></strong>?</p><p>Usuários vinculados a reservas não podem ser excluídos.</p><form method="post" action="${pageContext.request.contextPath}/controller_pessoa"><input type="hidden" name="tipo" value="USUARIO"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><input type="hidden" name="op" value="EXCLUIR"><input type="hidden" name="txtid" value="<%= c.getId() %>"><div class="acoes"><button type="button" class="botao-secundario" data-fechar>Voltar</button><button type="submit" class="botao-perigo">Confirmar exclusão</button></div></form></dialog>
<% } %>
<jsp:include page="/includes/mensagem.jsp"/></body></html>