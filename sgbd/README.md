# Instalacao local do Buckster

Para uma instalacao nova no Windows, com MySQL/MariaDB local em execucao, JDK compativel com o projeto (java e javac no PATH), NetBeans e Tomcat configurados. O instalador usa o Connector/J 9.2.0 incluido no projeto. Nao exige mysql.exe nem Workbench.

1. Clone o repositorio atualizado (incluindo as alteracoes de conexao externa da etapa 5.24.1.2).
2. Feche o Tomcat. Abra um PowerShell normal, na raiz do projeto.
3. Execute `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\sgbd\instalar_buckster.ps1` somente apos revisar e confiar no script. A politica vale apenas para esse processo.
4. Informe a porta, confirme INSTALAR, informe a conta administrativa e sua senha, e os dados do primeiro usuario do sistema. As senhas digitadas nao sao exibidas. A senha JDBC e gerada automaticamente.
5. Aguarde a confirmacao. Reinicie o Windows, abra o NetBeans, configure o servidor e execute F6. Entre com o e-mail e a senha do sistema escolhidos.

O instalador usa o esquema existente `buckster_ioo.sql`, cria as tabelas InnoDB, a conta `buckster_app@127.0.0.1` com SELECT/INSERT/UPDATE/DELETE e cadastra o primeiro usuario pelo PessoaDAO (PBKDF2). Nao importa backups nem dados reais. As variaveis BUCKSTER_DB_URL, BUCKSTER_DB_USER e BUCKSTER_DB_PASSWORD ficam no escopo User do Windows; nao sao um cofre criptografado. Nao compartilhe seu ambiente ou logs administrativos. A senha JDBC nao e passada na linha de comando nem gravada no repositorio; o servidor pode registrar comandos conforme sua configuracao de auditoria.

## Instalacao existente ou falha

Nao execute sobre um banco existente. O script recusa variaveis existentes, banco existente ou qualquer conta buckster_app existente. Nao altera a senha de root. DDL nao e transacional: uma falha pode deixar banco/tabelas/conta parcialmente criados. Nao ha exclusao automatica. Se falhar, consulte o ultimo passo exibido, confira o estado com uma conta administrativa e configure/redefina a conta local e as variaveis manualmente se necessario. Nao apague bancos existentes para tentar novamente. Se a gravacao das variaveis falhar, confira as tres individualmente sem exibir a senha. A senha aleatoria de uma instalacao interrompida pode precisar ser redefinida pelo administrador. Execute somente uma instancia do instalador por servidor.

Se o projeto nao compilar no NetBeans, confira a versao do JDK, o Tomcat e a referencia ao Connector/J. O instalador nao configura esses programas. Se o driver recusar a autenticacao, confira porta, conta, senha e configuracao TLS/autenticacao do servidor; nao desative protecoes automaticamente.

## Validacao antes de distribuir

Testar em computador/servidor novo: instalacao completa, reinicio, TesteConexao, login e quatro interfaces. Reexecutar e confirmar recusa sem alterar dados. Nao versionar backups, credenciais, arquivos privados ou compilados.
