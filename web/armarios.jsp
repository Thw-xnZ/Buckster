<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*,model.Armario,enums.StatusArmario,util.HtmlUtil"%>
<%
    if (request.getAttribute("larm") == null && request.getAttribute("falhaConsulta") == null) {
        response.sendRedirect(request.getContextPath() + "/controller_armario?op=CONSULTARTODOS"); return;
    }
    boolean falha = Boolean.TRUE.equals(request.getAttribute("falhaConsulta"));
    List<Armario> armarios = falha ? Collections.emptyList() : (List<Armario>) request.getAttribute("larm");
%>
<!DOCTYPE html>
<html lang="pt-BR"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Buckster | Armários</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/estilo.css">
<script defer src="${pageContext.request.contextPath}/js/modais.js"></script>
<script defer src="${pageContext.request.contextPath}/js/armarios.js"></script></head><body>
<jsp:include page="/includes/menu.jsp"><jsp:param name="paginaAtiva" value="armarios"/></jsp:include>
<main class="painel"><div class="painel-topo"><h1>Armários</h1><button type="button" class="botao-primario" data-abrir="novoArmario" <%= falha ? "disabled" : "" %>>+ Cadastrar Armário</button></div>
<% if (falha) { %><p class="aviso" role="alert">Não foi possível carregar os armarios.</p><% } %>
<div class="filtros"><input id="buscaArmarios" type="search" aria-label="Pesquisar armarios" placeholder="Pesquisar por ID, código ou descrição..."><select id="statusArmarios" aria-label="Status"><option value="">Status: todos</option><option value="DISPONIVEL">Disponível</option><option value="OCUPADO">Ocupado</option></select></div>
<div class="tabela-area"><table class="tabela" id="tabelaArmarios"><thead><tr><th>ID</th><th>Código</th><th>Descrição</th><th>Status</th><th>Cliente associado</th><th>Ações</th></tr></thead><tbody>
<% for (Armario c : armarios) { %>
<tr data-registro data-status="<%= c.getStatus().name() %>"><td><%= c.getId() %></td><td><%= HtmlUtil.escapar(c.getCodigo()) %></td><td><%= HtmlUtil.escapar(c.getDescricao()) %></td><td><span class="estado <%= c.getStatus() == StatusArmario.DISPONIVEL ? "estado-disponivel" : "estado-ocupado" %>"><%= c.getStatus() == StatusArmario.DISPONIVEL ? "Disponível" : "Ocupado" %></span></td><td><%= c.getCliente() == null ? "—" : HtmlUtil.escapar(c.getCliente().getNome()) %></td><td><div class="acoes"><button type="button" class="botao-secundario" data-abrir="editar<%= c.getId() %>">Editar</button><button type="button" class="botao-perigo" data-abrir="excluir<%= c.getId() %>">Excluir</button></div></td></tr>
<% } if (armarios.isEmpty() && !falha) { %><tr><td colspan="6">Nenhum armário cadastrado.</td></tr><% } %>
</tbody></table></div><p id="semResultados" hidden>Nenhum armário encontrado.</p></main>
<dialog class="dialogo" id="novoArmario" aria-label="Cadastrar armário"><h2>Cadastrar Armário</h2><form method="post" action="${pageContext.request.contextPath}/controller_armario"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><input type="hidden" name="op" value="CADASTRAR"><div class="campo-formulario"><label>Código<input name="txtcodigo" type="text" maxlength="20" required ></label></div><div class="campo-formulario"><label>Descrição<input name="txtdescricao" type="text" maxlength="255" required ></label></div><div class="acoes"><button type="button" class="botao-secundario" data-fechar>Voltar</button><button type="submit" class="botao-primario">Salvar</button></div></form></dialog>
<% for (Armario c : armarios) { %>
<dialog class="dialogo" id="editar<%= c.getId() %>" aria-label="Editar armário"><h2>Editar Armário</h2><form method="post" action="${pageContext.request.contextPath}/controller_armario"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><input type="hidden" name="op" value="ATUALIZAR"><input type="hidden" name="txtid" value="<%= c.getId() %>"><div class="campo-formulario"><label>Código<input name="txtcodigo" type="text" maxlength="20" required value="<%= HtmlUtil.escapar(c.getCodigo()) %>"></label></div><div class="campo-formulario"><label>Descrição<input name="txtdescricao" type="text" maxlength="255" required value="<%= HtmlUtil.escapar(c.getDescricao()) %>"></label></div><div class="acoes"><button type="button" class="botao-secundario" data-fechar>Voltar</button><button type="submit" class="botao-primario">Salvar</button></div></form></dialog>
<dialog class="dialogo" id="excluir<%= c.getId() %>" aria-label="Excluir armário"><h2>Excluir Armário</h2><p>Confirma a exclusão de <strong><%= HtmlUtil.escapar(c.getCodigo()) %></strong>?</p><p>Armários ocupados, vinculados a clientes ou com histórico de reservas não podem ser excluídos.</p><form method="post" action="${pageContext.request.contextPath}/controller_armario"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><input type="hidden" name="op" value="EXCLUIR"><input type="hidden" name="txtid" value="<%= c.getId() %>"><div class="acoes"><button type="button" class="botao-secundario" data-fechar>Voltar</button><button type="submit" class="botao-perigo">Confirmar exclusão</button></div></form></dialog>
<% } %>
<jsp:include page="/includes/mensagem.jsp"/></body></html>