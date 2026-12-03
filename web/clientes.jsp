<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*,model.Cliente,util.HtmlUtil"%>
<%
    if (request.getAttribute("lcli") == null && request.getAttribute("falhaConsulta") == null) {
        response.sendRedirect(request.getContextPath() + "/controller_pessoa?op=CONSULTARTODOS&tipo=CLIENTE"); return;
    }
    boolean falha = Boolean.TRUE.equals(request.getAttribute("falhaConsulta"));
    List<Cliente> clientes = falha ? Collections.emptyList() : (List<Cliente>) request.getAttribute("lcli");
%>
<!DOCTYPE html>
<html lang="pt-BR"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Buckster | Clientes</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/estilo.css">
<script defer src="${pageContext.request.contextPath}/js/modais.js"></script>
<script defer src="${pageContext.request.contextPath}/js/clientes.js"></script></head><body>
<jsp:include page="/includes/menu.jsp"><jsp:param name="paginaAtiva" value="clientes"/></jsp:include>
<main class="painel"><div class="painel-topo"><h1>Clientes</h1><button type="button" class="botao-primario" data-abrir="novoCliente" <%= falha ? "disabled" : "" %>>+ Cadastrar Cliente</button></div>
<% if (falha) { %><p class="aviso" role="alert">Não foi possível carregar os clientes.</p><% } %>
<div class="filtros"><input id="buscaClientes" type="search" aria-label="Pesquisar clientes" placeholder="Pesquisar por ID, nome, curso ou telefone..."></div>
<div class="tabela-area"><table class="tabela" id="tabelaClientes"><thead><tr><th>ID</th><th>Nome</th><th>Curso</th><th>Telefone</th><th>Ações</th></tr></thead><tbody>
<% for (Cliente c : clientes) { %>
<tr data-cliente><td><%= c.getId() %></td><td><%= HtmlUtil.escapar(c.getNome()) %></td><td><%= HtmlUtil.escapar(c.getCurso()) %></td><td><%= HtmlUtil.escapar(c.getTelefone()) %></td><td><div class="acoes"><button type="button" class="botao-secundario" data-abrir="editar<%= c.getId() %>">Editar</button><button type="button" class="botao-perigo" data-abrir="excluir<%= c.getId() %>">Excluir</button></div></td></tr>
<% } if (clientes.isEmpty() && !falha) { %><tr><td colspan="5">Nenhum cliente cadastrado.</td></tr><% } %>
</tbody></table></div><p id="semResultados" hidden>Nenhum cliente encontrado.</p></main>
<dialog class="dialogo" id="novoCliente" aria-label="Cadastrar cliente"><h2>Cadastrar Cliente</h2><form method="post" action="${pageContext.request.contextPath}/controller_pessoa"><input type="hidden" name="tipo" value="CLIENTE"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><input type="hidden" name="op" value="CADASTRAR"><div class="campo-formulario"><label>Nome<input name="txtnome" type="text" maxlength="100" required ></label></div><div class="campo-formulario"><label>Curso<input name="txtcurso" type="text" maxlength="100" ></label></div><div class="campo-formulario"><label>Telefone<input name="txttelefone" type="tel" maxlength="20" ></label></div><div class="acoes"><button type="button" class="botao-secundario" data-fechar>Voltar</button><button type="submit" class="botao-primario">Salvar</button></div></form></dialog>
<% for (Cliente c : clientes) { %>
<dialog class="dialogo" id="editar<%= c.getId() %>" aria-label="Editar cliente"><h2>Editar Cliente</h2><form method="post" action="${pageContext.request.contextPath}/controller_pessoa"><input type="hidden" name="tipo" value="CLIENTE"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><input type="hidden" name="op" value="ATUALIZAR"><input type="hidden" name="txtid" value="<%= c.getId() %>"><div class="campo-formulario"><label>Nome<input name="txtnome" type="text" maxlength="100" required value="<%= HtmlUtil.escapar(c.getNome()) %>"></label></div><div class="campo-formulario"><label>Curso<input name="txtcurso" type="text" maxlength="100" value="<%= HtmlUtil.escapar(c.getCurso()) %>"></label></div><div class="campo-formulario"><label>Telefone<input name="txttelefone" type="tel" maxlength="20" value="<%= HtmlUtil.escapar(c.getTelefone()) %>"></label></div><div class="acoes"><button type="button" class="botao-secundario" data-fechar>Voltar</button><button type="submit" class="botao-primario">Salvar</button></div></form></dialog>
<dialog class="dialogo" id="excluir<%= c.getId() %>" aria-label="Excluir cliente"><h2>Excluir Cliente</h2><p>Confirma a exclusão de <strong><%= HtmlUtil.escapar(c.getNome()) %></strong>?</p><p>Clientes vinculados a reservas ou armários não podem ser excluídos.</p><form method="post" action="${pageContext.request.contextPath}/controller_pessoa"><input type="hidden" name="tipo" value="CLIENTE"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><input type="hidden" name="op" value="EXCLUIR"><input type="hidden" name="txtid" value="<%= c.getId() %>"><div class="acoes"><button type="button" class="botao-secundario" data-fechar>Voltar</button><button type="submit" class="botao-perigo">Confirmar exclusão</button></div></form></dialog>
<% } %>
<jsp:include page="/includes/mensagem.jsp"/></body></html>