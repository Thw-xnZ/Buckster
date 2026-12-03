package filter;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
import util.CsrfUtil;
import util.SessoesUtil;

@WebFilter(filterName="FiltroAutenticacao", urlPatterns={"/*"})
public class FiltroAutenticacao implements Filter {
    private static final Set<String> ESTATICOS = new HashSet<>(Arrays.asList(
        "/CSS/estilo.css", "/js/modais.js", "/js/clientes.js", "/js/armarios.js", "/js/usuarios.js"));
    @Override public void init(FilterConfig config) {}
    @Override public void destroy() {}
    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("Referrer-Policy", "no-referrer");
        String p = req.getServletPath(), m = req.getMethod();
        boolean leitura = "GET".equals(m) || "HEAD".equals(m);
        if (!leitura && !"POST".equals(m)) { resp.sendError(405); return; }
        if (req.getPathInfo() != null || req.isRequestedSessionIdFromURL()) { resp.sendError(400); return; }
        if (ESTATICOS.contains(p)) { if (!leitura) resp.sendError(405); else chain.doFilter(req,resp); return; }
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);
        for (String[] valores : req.getParameterMap().values()) {
            if (valores.length != 1) { resp.sendError(400); return; }
        }
        boolean login = "/controller_login".equals(p), paginaLogin = "/login.jsp".equals(p);
        // Escritas de usuários e login/logout não se sobrepõem a requisições autenticadas.
        boolean exclusiva = !leitura && (login || ("/controller_pessoa".equals(p) && "USUARIO".equals(req.getParameter("tipo"))));
        Lock lock = exclusiva ? SessoesUtil.LOCK.writeLock() : SessoesUtil.LOCK.readLock();
        lock.lock();
        try {
            HttpSession s = req.getSession(false);
            boolean auth = SessoesUtil.valida(s);
            if (s != null && !auth) {
                try { if (s.getAttribute("usuarioLogado") != null) { s.invalidate(); s = null; } }
                catch (IllegalStateException ex) { s = null; }
            }
            String base = req.getContextPath(), reservas = "/controller_ordemR?op=CONSULTARTODOS";
            if (p.isEmpty() || "/".equals(p) || "/index.html".equals(p)) {
                if (!leitura) resp.sendError(405); else resp.sendRedirect(base + (auth ? reservas : "/login.jsp")); return;
            }
            if (!auth && !login && !paginaLogin) { resp.sendRedirect(base + "/login.jsp"); return; }
            if (paginaLogin) {
                if (!leitura) { resp.sendError(405); return; }
                if (auth) { resp.sendRedirect(base + reservas); return; }
            } else if ("/reservas.jsp".equals(p) || "/clientes.jsp".equals(p) || "/usuarios.jsp".equals(p) || "/armarios.jsp".equals(p) || "/cadastrarcliente.jsp".equals(p) || "/cadastrarusuario.jsp".equals(p)) {
                if (!leitura) { resp.sendError(405); return; }
                String destino = p.equals("/reservas.jsp") ? reservas : p.equals("/armarios.jsp") ? "/controller_armario?op=CONSULTARTODOS" : "/controller_pessoa?op=CONSULTARTODOS&tipo=" + (p.contains("usuario") ? "USUARIO" : "CLIENTE");
                resp.sendRedirect(base + destino); return;
            } else if (!login && !"/controller_pessoa".equals(p) && !"/controller_armario".equals(p) && !"/controller_ordemR".equals(p)) { resp.sendError(404); return; }
            String op = req.getParameter("op");
            if (leitura && op != null && !"CONSULTARTODOS".equals(op)) { resp.sendError(405); return; }
            if (!leitura) {
                if (!CsrfUtil.validar(s, req.getParameter("csrfToken"))) { resp.sendError(403); return; }
                if (login && ((auth && !"LOGOUT".equals(op)) || (!auth && !"LOGIN".equals(op)))) { resp.sendError(403); return; }
            }
            CsrfUtil.obterToken(req.getSession(true));
            chain.doFilter(req,resp);
        } finally { lock.unlock(); }
    }
}
