import DAO.PessoaDAO;
import model.Usuario;
import util.Conexao;
import util.SenhaUtil;
import java.io.Console;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.Arrays;
import java.util.Locale;

/** Inicializacao local, fora da aplicacao web. Somente para instalacoes novas. */
public class InstalarBuckster {
    public static void main(String[] args) {
        try {
            instalar(args);
        } catch (Exception e) {
            // Nao imprimir SQL, credenciais ou mensagens do driver.
            System.err.println("Instalacao interrompida: " + e.getClass().getSimpleName()
                    + (e instanceof SQLException ? " (SQLState " + ((SQLException)e).getSQLState() + ")" : ""));
            System.err.println("Confira o ultimo passo exibido. Nenhum banco sera apagado automaticamente.");
            System.exit(1);
        }
    }

    private static void instalar(String[] args) throws Exception {
        Console console = System.console();
        if (console == null) throw new IllegalStateException("Console interativo necessario");
        String url = System.getenv("BUCKSTER_DB_URL");
        String senhaApp = System.getenv("BUCKSTER_DB_PASSWORD");
        if (url == null || !url.matches("jdbc:mysql://127\\.0\\.0\\.1:[0-9]+/buckster_ioo")
                || !"buckster_app".equals(System.getenv("BUCKSTER_DB_USER"))
                || senhaApp == null || !senhaApp.matches("[0-9a-f]{64}")) {
            throw new IllegalStateException("Ambiente de instalacao invalido");
        }
        String sql = Files.readString(Path.of(args[0]), StandardCharsets.UTF_8)
                .replace("\uFEFF", "").replaceAll("(?m)^\\s*--[^\\r\\n]*", "");
        String[] partes = sql.trim().split(";\\s*");
        String[] tabelas = {"pessoa", "cliente", "usuario", "armarios", "ordemreserva"};
        if (partes.length != 7 || !partes[0].trim().equalsIgnoreCase("create database buckster_ioo")
                || !partes[1].trim().equalsIgnoreCase("use buckster_ioo")) {
            throw new IllegalStateException("Script de estrutura diferente do esperado");
        }
        for (int i = 0; i < tabelas.length; i++) {
            if (!partes[i+2].trim().toLowerCase(Locale.ROOT).matches("(?s)create\\s+table\\s+" + tabelas[i] + "\\s*\\(.*\\)"))
                throw new IllegalStateException("Estrutura diferente do esperado");
        }
        String admin = console.readLine("Usuario administrativo do banco [root]: ").trim();
        if (admin.isEmpty()) admin = "root";
        char[] senhaAdmin = console.readPassword("Senha administrativa (Enter se vazia): ");
        if (senhaAdmin == null) throw new IllegalStateException();
        String nome = console.readLine("Nome do primeiro usuario: ").trim();
        String email = console.readLine("E-mail do primeiro usuario: ").trim().toLowerCase(Locale.ROOT);
        String login = console.readLine("Login cadastral: ").trim();
        if (nome.isEmpty() || nome.length()>100 || email.length()>150 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || login.isEmpty() || login.length()>50) {
            System.err.println("Nome, e-mail ou login invalido.");
            throw new IllegalArgumentException();
        }
        char[] senha = console.readPassword("Senha do sistema (8 a 128 caracteres): ");
        char[] confirmacao = console.readPassword("Confirme a senha do sistema: ");
        try {
            if (senha == null || !Arrays.equals(senha, confirmacao)) throw new IllegalArgumentException("Senhas diferentes");
            SenhaUtil.validarNovaSenha(new String(senha));
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection con = DriverManager.getConnection(url.substring(0, url.lastIndexOf('/')+1), admin, new String(senhaAdmin));
                 Statement st = con.createStatement()) {
                System.out.println("Verificando se a instalacao e nova...");
                try (ResultSet rs = st.executeQuery("SELECT SCHEMA_NAME FROM information_schema.SCHEMATA WHERE SCHEMA_NAME='buckster_ioo'")) {
                    if (rs.next()) { System.err.println("Banco ja existe. Nenhuma alteracao realizada."); throw new IllegalStateException(); }
                }
                try (ResultSet rs = st.executeQuery("SELECT User FROM mysql.user WHERE User='buckster_app'")) {
                    if (rs.next()) { System.err.println("Conta buckster_app ja existe. Nenhuma alteracao realizada."); throw new IllegalStateException(); }
                }
                System.out.println("Criando banco e tabelas...");
                st.execute("CREATE DATABASE buckster_ioo CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");
                st.execute(partes[1]);
                st.execute("SET SESSION default_storage_engine=InnoDB");
                for (int i=2; i<partes.length; i++) st.execute(partes[i]);
                System.out.println("Criando conta JDBC com permissoes limitadas...");
                st.execute("CREATE USER 'buckster_app'@'127.0.0.1' IDENTIFIED BY '" + senhaApp + "'");
                st.execute("GRANT SELECT, INSERT, UPDATE, DELETE ON buckster_ioo.* TO 'buckster_app'@'127.0.0.1'");
            }
            System.out.println("Validando conexao JDBC e cadastrando primeiro usuario...");
            try (Connection con = Conexao.getConexaoMySQL(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT DATABASE(), (SELECT COUNT(*) FROM usuario)")) {
                if (!rs.next() || !"buckster_ioo".equals(rs.getString(1)) || rs.getInt(2)!=0) throw new IllegalStateException();
            }
            Usuario u = new Usuario();
            u.setNome(nome); u.setEmail(email); u.setLogin(login); u.setSenha(new String(senha));
            PessoaDAO dao = new PessoaDAO();
            dao.cadastrar(u);
            if (dao.autenticar(email, new String(senha)) == null) throw new IllegalStateException("Validacao de login falhou");
            System.out.println("Banco, conta JDBC e primeiro usuario validados.");
        } finally {
            Arrays.fill(senhaAdmin, '\0');
            if (senha != null) Arrays.fill(senha, '\0');
            if (confirmacao != null) Arrays.fill(confirmacao, '\0');
        }
    }
}
