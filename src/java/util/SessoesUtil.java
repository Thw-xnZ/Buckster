package util;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.servlet.http.HttpSession;
import model.Usuario;

/** Controle local à instância da aplicação. Chamado sob o lock do filtro. */
public final class SessoesUtil {
    public static final ReentrantReadWriteLock LOCK = new ReentrantReadWriteLock(true);
    private static final Map<Integer, String> versoes = new HashMap<>();
    private SessoesUtil() {}
    public static void registrar(HttpSession s, Usuario u) {
        s.setAttribute("versaoSessao", versoes.computeIfAbsent(u.getId(), k -> UUID.randomUUID().toString()));
    }
    public static boolean valida(HttpSession s) {
        if (s == null) return false;
        try {
            Object u = s.getAttribute("usuarioLogado");
            Object v = s.getAttribute("versaoSessao");
            return u instanceof Usuario && v != null && v.equals(versoes.get(((Usuario) u).getId()));
        } catch (IllegalStateException ex) { return false; }
    }
    public static void revogar(int id) { versoes.remove(id); }
}
