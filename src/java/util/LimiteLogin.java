package util;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

/** Janela de cinco minutos; limite por IP e por IP + identificação. */
public final class LimiteLogin {
    private static final long JANELA = 300_000_000_000L;
    private static final int MAX = 10000;
    private static final Map<String, Entrada> entradas = new HashMap<>();
    private static final class Entrada { int falhas; long inicio = System.nanoTime(); }
    private LimiteLogin() {}
    private static String chave(String ip, String email) {
        String e = email == null || email.length() > 150 ? "" : email.trim().toLowerCase(Locale.ROOT);
        return "conta:" + ip + "|" + e;
    }
    public static synchronized boolean permitido(String ip, String email) {
        long agora = System.nanoTime();
        entradas.values().removeIf(e -> agora - e.inicio >= JANELA);
        String a = "ip:" + ip, b = chave(ip, email);
        int novas = (entradas.containsKey(a) ? 0 : 1) + (entradas.containsKey(b) ? 0 : 1);
        if (entradas.size() + novas > MAX) return false;
        return entradas.computeIfAbsent(a,k -> new Entrada()).falhas < 5
            && entradas.computeIfAbsent(b,k -> new Entrada()).falhas < 5;
    }
    public static synchronized void falha(String ip, String email) {
        for (String k : new String[]{"ip:" + ip, chave(ip,email)}) {
            Entrada e = entradas.get(k);
            if (e != null && ++e.falhas == 5) e.inicio = System.nanoTime();
        }
    }
    public static synchronized void sucesso(String ip, String email) { entradas.remove(chave(ip,email)); }
}
