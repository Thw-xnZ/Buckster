/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 *
 * @author pablo
 */

public final class SenhaUtil {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";

    private static final String PREFIXO = "pbkdf2-sha256";

    private static final int ITERACOES = 600000;
    private static final int TAMANHO_SALT = 16;
    private static final int TAMANHO_HASH = 32;

    private static final int MINIMO_SENHA = 8;
    private static final int MAXIMO_SENHA = 128;

    private static final SecureRandom RANDOM = new SecureRandom();

    private SenhaUtil() {
    }

    // Validar os requisitos de uma nova senha
    public static void validarNovaSenha(String senha) {

        if (senha == null) {
            throw new IllegalArgumentException("A senha deve ser informada.");
        }

        int comprimento = senha.codePointCount(0, senha.length());

        if (comprimento < MINIMO_SENHA || comprimento > MAXIMO_SENHA) {

            throw new IllegalArgumentException(
                    "A senha deve possuir entre 8 e 128 caracteres.");
        }
    }

    // Gerar uma representacao segura da senha
    public static String gerarHash(String senha)
            throws GeneralSecurityException {

        if (senha == null || senha.isEmpty()) {
            throw new IllegalArgumentException("A senha deve ser informada.");
        }

        byte[] salt = new byte[TAMANHO_SALT];
        RANDOM.nextBytes(salt);

        byte[] hash = gerarHashInterno(senha, salt, ITERACOES);

        try {
            return PREFIXO + "$" + ITERACOES + "$" + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(hash);
        } finally {
            Arrays.fill(hash, (byte) 0);
        }
    }

    // Verificar uma senha utilizando o hash armazenado
    public static boolean verificarSenha(String senha, String senhaArmazenada) throws GeneralSecurityException {

        if (senha == null || senha.isEmpty()
                || senhaArmazenada == null) {
            return false;
        }

        String[] partes = senhaArmazenada.split("\\$", -1);

        if (partes.length != 4 || !PREFIXO.equals(partes[0])) {
            return false;
        }

        int iteracoes;
        byte[] salt;
        byte[] hashArmazenado;

        try {
            iteracoes = Integer.parseInt(partes[1]);

            if (iteracoes < ITERACOES || iteracoes > 2000000) {
                return false;
            }

            salt = Base64.getDecoder().decode(partes[2]);

            hashArmazenado = Base64.getDecoder().decode(partes[3]);

        } catch (IllegalArgumentException e) {
            return false;
        }

        if (salt.length != TAMANHO_SALT || hashArmazenado.length != TAMANHO_HASH) {
            return false;
        }

        byte[] hashCalculado = gerarHashInterno(senha, salt, iteracoes);

        try {
            return MessageDigest.isEqual(hashArmazenado, hashCalculado);
        } finally {
            Arrays.fill(hashCalculado, (byte) 0);
        }
    }

    // Executar o algoritmo PBKDF2
    private static byte[] gerarHashInterno(String senha, byte[] salt, int iteracoes) throws GeneralSecurityException {

        char[] caracteres = senha.toCharArray();

        PBEKeySpec especificacao = new PBEKeySpec(caracteres, salt, iteracoes, TAMANHO_HASH * 8);

        try {
            SecretKeyFactory fabrica = SecretKeyFactory.getInstance(ALGORITMO);

            return fabrica.generateSecret(especificacao).getEncoded();

        } finally {
            especificacao.clearPassword();
            Arrays.fill(caracteres, '\0');
        }
    }
}
