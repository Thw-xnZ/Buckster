<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*,java.time.LocalDate,model.*,enums.*,util.HtmlUtil"%>
<%
    if (request.getAttribute("larm") == null && request.getAttribute("falhaConsulta") == null) {
        response.sendRedirect(request.getContextPath() + "/controller_ordemR?op=CONSULTARTODOS");
        return;
    }
    boolean falha = Boolean.TRUE.equals(request.getAttribute("falhaConsulta"));
    List<Armario> armarios = falha ? Collections.emptyList() : (List<Armario>) request.getAttribute("larm");
    List<Cliente> clientes = falha ? Collections.emptyList() : (List<Cliente>) request.getAttribute("lcli");
    List<OrdemReserva> ordens = falha ? Collections.emptyList() : (List<OrdemReserva>) request.getAttribute("lordens");
    Map<Integer, OrdemReserva> ativas = new HashMap<>();
    Set<Integer> duplicadas = new HashSet<>();
    for (OrdemReserva o : ordens) {
        if (o.getStatus() == StatusReserva.RESERVADO && o.getArmario() != null) {
            int id = o.getArmario().getId();
            if (ativas.put(id, o) != null) duplicadas.add(id);
        }
    }
    String hoje = LocalDate.now().toString();
    boolean podeReservar = !clientes.isEmpty() && armarios.stream().anyMatch(a -> a.getStatus() == StatusArmario.DISPONIVEL && a.getCliente() == null && !ativas.containsKey(a.getId()));
%>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Buckster | Reservas</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/estilo.css">
    <script defer src="${pageContext.request.contextPath}/js/modais.js"></script>
</head>
<body>
<jsp:include page="/includes/menu.jsp"><jsp:param name="paginaAtiva" value="reservas"/></jsp:include>
<main class="painel">
    <div class="painel-topo">
        <h1>Reservas</h1>
        <button type="button" class="botao-primario" data-abrir="novaReserva" <%= podeReservar ? "" : "disabled" %>>+ Nova Reserva</button>
    </div>
    <% if (falha) { %><p class="aviso" role="alert">Não foi possível carregar os registros. Atualize a página para tentar novamente.</p><% } %>
    <div class="filtros">
        <input id="busca" type="search" aria-label="Pesquisar armário ou cliente" placeholder="Pesquisar por ID, código ou cliente...">
        <select id="filtroStatus" aria-label="Status"><option value="">Status: todos</option><option value="DISPONIVEL">Disponível</option><option value="OCUPADO">Ocupado</option></select>
        <input id="filtroLocal" type="search" aria-label="Local ou descrição" placeholder="Local / descrição">
    </div>
    <div class="tabela-area">
        <table class="tabela" id="tabelaReservas">
            <thead><tr><th>ID Armário</th><th>Descrição</th><th>Status</th><th>Cliente associado</th><th>Ações</th></tr></thead>
            <tbody>
            <% for (Armario a : armarios) {
                OrdemReserva o = ativas.get(a.getId());
                boolean livre = a.getStatus() == StatusArmario.DISPONIVEL;
                boolean reservar = livre && a.getCliente() == null && o == null && !clientes.isEmpty();
                boolean gerenciar = a.getStatus() == StatusArmario.OCUPADO && o != null && !duplicadas.contains(a.getId()) && a.getCliente() != null && o.getCliente() != null && a.getCliente().getId() == o.getCliente().getId();
            %>
                <tr data-status="<%= a.getStatus().name() %>" data-local="<%= HtmlUtil.escapar(a.getDescricao()) %>">
                    <td><%= HtmlUtil.escapar(a.getCodigo()) %> <small>(<%= a.getId() %>)</small></td>
                    <td><%= HtmlUtil.escapar(a.getDescricao()) %></td>
                    <td><span class="estado <%= livre ? "estado-disponivel" : "estado-ocupado" %>"><%= livre ? "Disponível" : "Ocupado" %></span></td>
                    <td><%= a.getCliente() == null ? "—" : HtmlUtil.escapar(a.getCliente().getNome()) %></td>
                    <td>
                        <% if (reservar) { %><button type="button" class="botao-primario" data-abrir="novaReserva" data-armario="<%= a.getId() %>">Reservar</button>
                        <% } else if (gerenciar) { %><button type="button" class="botao-secundario" data-abrir="gerenciar<%= o.getId() %>">Gerenciar</button>
                        <% } else { %>Indisponível para operação<% } %>
                    </td>
                </tr>
            <% } if (armarios.isEmpty() && !falha) { %><tr><td colspan="5">Nenhum armário cadastrado.</td></tr><% } %>
            </tbody>
        </table>
    </div>
</main>
<dialog class="dialogo" id="novaReserva" aria-labelledby="tituloNova">
    <h2 id="tituloNova">Nova Reserva</h2>
    <form method="post" action="${pageContext.request.contextPath}/controller_ordemR">
        <input type="hidden" name="op" value="CADASTRAR">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
        <div class="campo-formulario"><label for="cliente">Cliente</label><select id="cliente" name="txtcliente" required><option value="">Selecione</option>
            <% for (Cliente c : clientes) { %><option value="<%= c.getId() %>"><%= HtmlUtil.escapar(c.getNome()) %> (#<%= c.getId() %>)</option><% } %>
        </select></div>
        <div class="campo-formulario"><label for="armario">Armário disponível</label><select id="armario" name="txtarmario" required><option value="">Selecione</option>
            <% for (Armario a : armarios) { if (a.getStatus() == StatusArmario.DISPONIVEL && a.getCliente() == null && !ativas.containsKey(a.getId())) { %><option value="<%= a.getId() %>"><%= HtmlUtil.escapar(a.getCodigo()) %> — <%= HtmlUtil.escapar(a.getDescricao()) %></option><% }} %>
        </select></div>
        <div class="campo-formulario"><label>Data de início (hoje)</label><input type="date" value="<%= hoje %>" readonly></div>
        <div class="campo-formulario"><label for="fim">Data final</label><input type="date" id="fim" name="txtdatafim" min="<%= hoje %>" value="<%= hoje %>" required></div>
        <div class="acoes"><button type="button" class="botao-secundario" data-fechar>Voltar</button><button type="submit" class="botao-primario">Confirmar reserva</button></div>
    </form>
</dialog>
<% for (Armario a : armarios) {
    OrdemReserva o = ativas.get(a.getId());
    if (a.getStatus() != StatusArmario.OCUPADO || o == null || duplicadas.contains(a.getId()) || a.getCliente() == null || o.getCliente() == null || a.getCliente().getId() != o.getCliente().getId()) continue;
%>
<dialog class="dialogo" id="gerenciar<%= o.getId() %>" aria-label="Gerenciar reserva">
    <h2>Gerenciar reserva #<%= o.getId() %></h2>
    <p>Armário: <%= HtmlUtil.escapar(a.getCodigo()) %><br>Cliente: <%= HtmlUtil.escapar(o.getCliente().getNome()) %><br>Início: <%= o.getDataInicio() %></p>
    <form method="post" action="${pageContext.request.contextPath}/controller_ordemR">
        <input type="hidden" name="op" value="ATUALIZAR"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><input type="hidden" name="txtid" value="<%= o.getId() %>">
        <div class="campo-formulario"><label for="fim<%= o.getId() %>">Data final</label><input type="date" id="fim<%= o.getId() %>" name="txtdatafim" min="<%= hoje %>" value="<%= o.getDataFim() %>" required></div>
        <button class="botao-primario" type="submit">Salvar data final</button>
    </form>
    <hr>
    <p>Finalizar registra a devolução. Cancelar encerra a reserva sem registrar devolução.</p>
    <form method="post" action="${pageContext.request.contextPath}/controller_ordemR" class="acoes">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><input type="hidden" name="txtid" value="<%= o.getId() %>">
        <button type="button" class="botao-secundario" data-fechar>Voltar</button>
        <button type="submit" name="op" value="FINALIZAR" class="botao-primario">Finalizar</button>
        <button type="submit" name="op" value="CANCELAR" class="botao-perigo">Cancelar reserva</button>
    </form>
</dialog>
<% } %>
    <jsp:include page="/includes/mensagem.jsp"/>
</body>
</html>
