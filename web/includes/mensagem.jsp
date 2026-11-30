<%-- 
    Document   : mensagem
    Created on : 29 de nov. de 2026, 17:36:56
    Author     : pablo
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<%!
    private String escaparHTML(String texto) {
        if (texto == null) {
            return "";
        }

        return texto.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
%>

<%
    String tipoMensagem = (String) session.getAttribute("mensagemTipo");
    String textoMensagem = (String) session.getAttribute("mensagemTexto");

    session.removeAttribute("mensagemTipo");
    session.removeAttribute("mensagemTexto");

    boolean exibirMensagem = tipoMensagem != null
            && textoMensagem != null;
%>

<% if (exibirMensagem) { %>

<style>
    .modal-mensagem {
        position: fixed;
        inset: 0;
        background: rgba(0, 0, 0, 0.5);
        display: flex;
        justify-content: center;
        align-items: center;
        z-index: 9999;
    }

    .modal-conteudo {
        background: white;
        width: 90%;
        max-width: 420px;
        padding: 28px;
        border-radius: 12px;
        text-align: center;
        box-shadow: 0 8px 30px rgba(0, 0, 0, 0.2);
    }

    .modal-conteudo h2 {
        margin-top: 0;
    }

    .modal-sucesso h2 {
        color: #198754;
    }

    .modal-erro h2 {
        color: #dc3545;
    }

    .modal-conteudo button {
        margin-top: 20px;
        padding: 10px 24px;
        border: none;
        border-radius: 6px;
        background: #333;
        color: white;
        cursor: pointer;
    }
</style>

<div class="modal-mensagem" id="modalMensagem">
    <div class="modal-conteudo <%= "SUCESSO".equals(tipoMensagem) ? "modal-sucesso" : "modal-erro" %>">

        <% if ("SUCESSO".equals(tipoMensagem)) { %>
            <h2>Operação realizada!</h2>
        <% } else { %>
            <h2>Não foi possível realizar a operação</h2>
        <% } %>

        <p><%= escaparHTML(textoMensagem) %></p>

        <button type="button" onclick="fecharMensagem()">
            Fechar
        </button>
    </div>
</div>

<script>
    function fecharMensagem() {
        const modal = document.getElementById("modalMensagem");

        if (modal) {
            modal.remove();
        }
    }
</script>

<% } %>
