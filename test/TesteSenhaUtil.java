/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.security.GeneralSecurityException;
import java.util.Base64;
import util.SenhaUtil;

/**
 *
 * @author pablo
 */

public class TesteSenhaUtil {

    private static int aprovados = 0;
    private static int reprovados = 0;

    public static void main(String[] args)
            throws GeneralSecurityException {

        long inicio = System.nanoTime();

        System.out.println(
                "Iniciando testes da classe SenhaUtil...");

        testarValidacao();
        testarGeracao();
        testarVerificacao();
        testarFormatosInvalidos();
        testarSenhaLegada();

        long duracao = System.nanoTime() - inicio;

        System.out.println("\n================================");
        System.out.println("RESULTADO FINAL");
        System.out.println("================================");
        System.out.println("Aprovados: " + aprovados);
        System.out.println("Reprovados: " + reprovados);
        System.out.println("Total: " + (aprovados + reprovados));

        System.out.printf(
                "Tempo total: %.3f segundos%n",
                duracao / 1_000_000_000.0);

        if (reprovados == 0 && aprovados == 36) {
            System.out.println(
                    "SUCESSO: Todos os testes foram aprovados.");
        } else {
            throw new AssertionError(
                    "FALHA: Resultado inesperado nos testes.");
        }
    }

    // Grupo A - Validacao de novas senhas
    private static void testarValidacao() {

        System.out.println("\nGRUPO A - VALIDACAO");

        verificarValidacao("A01 - Senha nula",
                null, false);

        verificarValidacao("A02 - Senha vazia",
                "", false);

        verificarValidacao("A03 - Sete caracteres",
                "1234567", false);

        verificarValidacao("A04 - Oito caracteres",
                "12345678", true);

        verificarValidacao("A05 - Quinze caracteres",
                "a".repeat(15), true);

        verificarValidacao("A06 - 128 caracteres",
                "a".repeat(128), true);

        verificarValidacao("A07 - 129 caracteres",
                "a".repeat(129), false);

        verificarValidacao("A08 - Senha com espacos",
                " abcdef ", true);

        verificarValidacao("A09 - Caracteres especiais",
                "!@#$%&*?", true);

        verificarValidacao("A10 - Caracteres Unicode",
                "\u00E1\u00E9\u00ED\u00F3\u00FAabc", true);
    }

    // Grupo B - Geracao de hashes
    private static void testarGeracao()
            throws GeneralSecurityException {

        System.out.println("\nGRUPO B - GERACAO DE HASHES");

        String senha = "SenhaTeste123!";

        String hash1 = SenhaUtil.gerarHash(senha);
        String hash2 = SenhaUtil.gerarHash(senha);

        String[] partes1 = hash1.split("\\$", -1);
        String[] partes2 = hash2.split("\\$", -1);

        boolean estruturaValida = partes1.length == 4;

        registrar("B01 - Estrutura com quatro partes",
                estruturaValida);

        registrar("B02 - Algoritmo e iteracoes",
                estruturaValida
                && partes1[0].equals("pbkdf2-sha256")
                && partes1[1].equals("600000"));

        registrar("B03 - Salt de 16 bytes",
                estruturaValida
                && tamanhoBase64(partes1[2], 16));

        registrar("B04 - Hash de 32 bytes",
                estruturaValida
                && tamanhoBase64(partes1[3], 32));

        registrar("B05 - Compatibilidade com VARCHAR(255)",
                hash1.length() == 90
                && hash1.length() <= 255);

        registrar("B06 - Salts e hashes diferentes",
                estruturaValida
                && partes2.length == 4
                && !partes1[2].equals(partes2[2])
                && !partes1[3].equals(partes2[3]));
    }

    // Grupo C - Verificacao de senhas
    private static void testarVerificacao()
            throws GeneralSecurityException {

        System.out.println("\nGRUPO C - VERIFICACAO");

        String senha = "SenhaTeste123!";
        String hash = SenhaUtil.gerarHash(senha);

        registrar("C01 - Senha correta",
                SenhaUtil.verificarSenha(senha, hash));

        registrar("C02 - Senha incorreta",
                !SenhaUtil.verificarSenha(
                        "SenhaIncorreta123!", hash));

        registrar("C03 - Diferenca entre maiusculas",
                !SenhaUtil.verificarSenha(
                        "senhateste123!", hash));

        registrar("C04 - Senha nula",
                !SenhaUtil.verificarSenha(null, hash));

        registrar("C05 - Senha vazia",
                !SenhaUtil.verificarSenha("", hash));

        String senhaEspacos = " SenhaTeste ";
        String hashEspacos =
                SenhaUtil.gerarHash(senhaEspacos);

        registrar("C06 - Preservacao dos espacos",
                SenhaUtil.verificarSenha(
                        senhaEspacos, hashEspacos)
                && !SenhaUtil.verificarSenha(
                        senhaEspacos.trim(), hashEspacos));
    }

    // Grupo D - Formatos invalidos
    private static void testarFormatosInvalidos()
            throws GeneralSecurityException {

        System.out.println("\nGRUPO D - FORMATOS INVALIDOS");

        String senha = "SenhaTeste123!";
        String hash = SenhaUtil.gerarHash(senha);

        String[] partes = hash.split("\\$", -1);

        registrar("D01 - Hash nulo",
                !SenhaUtil.verificarSenha(senha, null));

        registrar("D02 - Hash vazio",
                !SenhaUtil.verificarSenha(senha, ""));

        registrar("D03 - Texto puro",
                !SenhaUtil.verificarSenha(senha, senha));

        registrar("D04 - Prefixo incorreto",
                !SenhaUtil.verificarSenha(
                        senha,
                        hash.replace(
                                "pbkdf2-sha256", "invalido")));

        registrar("D05 - Quantidade incorreta de partes",
                !SenhaUtil.verificarSenha(
                        senha, hash + "$extra"));

        registrar("D06 - Iteracoes nao numericas",
                !SenhaUtil.verificarSenha(
                        senha,
                        montarHash(partes, 1, "abc")));

        registrar("D07 - Iteracoes abaixo do limite",
                !SenhaUtil.verificarSenha(
                        senha,
                        montarHash(partes, 1, "599999")));

        registrar("D08 - Iteracoes acima do limite",
                !SenhaUtil.verificarSenha(
                        senha,
                        montarHash(partes, 1, "2000001")));

        registrar("D09 - Base64 invalido",
                !SenhaUtil.verificarSenha(
                        senha,
                        montarHash(partes, 2, "%%%")));

        registrar("D10 - Tamanho incorreto dos componentes",
                !SenhaUtil.verificarSenha(
                        senha,
                        montarHash(partes, 2, "YQ=="))
                && !SenhaUtil.verificarSenha(
                        senha,
                        montarHash(partes, 3, "YQ==")));
    }

    // Grupo E - Compatibilidade com senhas legadas
    private static void testarSenhaLegada()
            throws GeneralSecurityException {

        System.out.println("\nGRUPO E - SENHAS LEGADAS");

        // Valor ficticio, sem relacao com o banco
        String senhaLegada = "abc123";

        verificarValidacao(
                "E01 - Recusar como nova senha",
                senhaLegada, false);

        String hash = SenhaUtil.gerarHash(senhaLegada);

        registrar("E02 - Permitir hashing da senha legada",
                hash.startsWith("pbkdf2-sha256$"));

        registrar("E03 - Verificar senha legada protegida",
                SenhaUtil.verificarSenha(
                        senhaLegada, hash));

        registrar("E04 - Recusar senha legada incorreta",
                !SenhaUtil.verificarSenha(
                        "abc124", hash));
    }

    // Auxiliar para testar a validacao de comprimento
    private static void verificarValidacao(
            String descricao,
            String senha,
            boolean esperado) {

        boolean aceita;

        try {
            SenhaUtil.validarNovaSenha(senha);
            aceita = true;

        } catch (IllegalArgumentException e) {
            aceita = false;
        }

        registrar(descricao, aceita == esperado);
    }

    // Auxiliar para conferir o tamanho em bytes
    private static boolean tamanhoBase64(
            String valor, int tamanhoEsperado) {

        try {
            return Base64.getDecoder()
                    .decode(valor).length == tamanhoEsperado;

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // Auxiliar para simular hashes malformados
    private static String montarHash(
            String[] partes, int indice, String valor) {

        String[] copia = partes.clone();
        copia[indice] = valor;

        return String.join("$", copia);
    }

    // Registrar o resultado de cada teste
    private static void registrar(
            String descricao, boolean resultado) {

        if (resultado) {
            aprovados++;
            System.out.println("[OK] " + descricao);

        } else {
            reprovados++;
            System.out.println("[FALHA] " + descricao);
        }
    }
}
