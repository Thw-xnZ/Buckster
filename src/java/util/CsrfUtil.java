/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.servlet.http.HttpSession;

/**
 *
 * @author pablo
 */

public final class CsrfUtil {

    private static final SecureRandom RANDOM =
            new SecureRandom();

    private static final String ATRIBUTO = "csrfToken";

    private CsrfUtil() {
    }

    public static String obterToken(HttpSession sessao) {

        synchronized (sessao) {

            String token =
                    (String) sessao.getAttribute(ATRIBUTO);

            if (token == null) {
                token = renovarToken(sessao);
            }

            return token;
        }
    }

    public static String renovarToken(HttpSession sessao) {

        byte[] bytes = new byte[32];

        RANDOM.nextBytes(bytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        sessao.setAttribute(ATRIBUTO, token);

        return token;
    }

    public static boolean validar(
            HttpSession sessao, String tokenRecebido) {

        if (sessao == null || tokenRecebido == null
                || tokenRecebido.length() != 43) {

            return false;
        }

        String tokenEsperado =
                (String) sessao.getAttribute(ATRIBUTO);

        if (tokenEsperado == null) {
            return false;
        }

        return MessageDigest.isEqual(
                tokenEsperado.getBytes(StandardCharsets.UTF_8),
                tokenRecebido.getBytes(StandardCharsets.UTF_8));
    }
}
