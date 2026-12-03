# Instalador local do Buckster - Windows PowerShell 5.1 / PowerShell 7.
# Executar somente em uma instalacao nova, com o Tomcat desligado.
$ErrorActionPreference = 'Stop'
$raiz = Split-Path -Parent $PSScriptRoot
$nomes = @('BUCKSTER_DB_URL', 'BUCKSTER_DB_USER', 'BUCKSTER_DB_PASSWORD')
$anteriores = @{}
foreach ($n in $nomes) {
    $anteriores[$n] = [Environment]::GetEnvironmentVariable($n, 'Process')
    if ($null -ne [Environment]::GetEnvironmentVariable($n, 'User') -or $null -ne $anteriores[$n] -or $null -ne [Environment]::GetEnvironmentVariable($n, 'Machine')) {
        throw 'Configuracao Buckster ja existente. Instalador destinado apenas a computadores novos.'
    }
}
$java = (Get-Command java.exe -CommandType Application).Source
$javac = (Get-Command javac.exe -CommandType Application).Source
$jar = Join-Path $raiz 'web\WEB-INF\lib\mysql-connector-j-9.2.0.jar'
$sql = Join-Path $PSScriptRoot 'buckster_ioo.sql'
$fontes = @('model\Pessoa.java','model\Cliente.java','model\Usuario.java','util\Conexao.java','util\SenhaUtil.java','DAO\PessoaDAO.java') | ForEach-Object { Join-Path (Join-Path $raiz 'src\java') $_ }
$fontes += Join-Path $PSScriptRoot 'InstalarBuckster.java'
foreach ($arquivo in @($jar, $sql) + $fontes) {
    if (-not (Test-Path -LiteralPath $arquivo -PathType Leaf)) { throw "Arquivo ausente: $arquivo" }
}
$portaTexto = Read-Host 'Porta local do MySQL/MariaDB [3306]'
if ([string]::IsNullOrWhiteSpace($portaTexto)) { $portaTexto = '3306' }
$porta = 0
if (-not [int]::TryParse($portaTexto, [ref]$porta) -or $porta -lt 1 -or $porta -gt 65535) { throw 'Porta invalida.' }
Write-Host 'O instalador criara um banco novo e uma senha JDBC aleatoria. Nao use em banco existente.'
if ((Read-Host 'Digite INSTALAR para continuar') -cne 'INSTALAR') { return }
$temp = Join-Path ([IO.Path]::GetTempPath()) ('buckster-install-' + [Guid]::NewGuid().ToString('N'))
$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
try {
    New-Item -ItemType Directory -Path $temp | Out-Null
    & $javac -encoding UTF-8 -cp $jar -d $temp @fontes
    if ($LASTEXITCODE -ne 0) { throw 'Falha de compilacao. Banco nao alterado.' }
    $rng.GetBytes($bytes)
    $senhaApp = [BitConverter]::ToString($bytes).Replace('-', '').ToLowerInvariant()
    $env:BUCKSTER_DB_URL = "jdbc:mysql://127.0.0.1:$porta/buckster_ioo"
    $env:BUCKSTER_DB_USER = 'buckster_app'
    $env:BUCKSTER_DB_PASSWORD = $senhaApp
    & $java -cp "$temp;$jar" InstalarBuckster $sql
    if ($LASTEXITCODE -ne 0) { throw 'Instalacao nao concluida. Consulte README.md antes de repetir.' }
    foreach ($n in $nomes) {
        [Environment]::SetEnvironmentVariable($n, [Environment]::GetEnvironmentVariable($n, 'Process'), 'User')
    }
    Write-Host 'Instalacao concluida. Reinicie o Windows, abra o NetBeans e execute o projeto.' -ForegroundColor Green
} finally {
    foreach ($n in $nomes) { [Environment]::SetEnvironmentVariable($n, $anteriores[$n], 'Process') }
    [Array]::Clear($bytes, 0, $bytes.Length)
    $rng.Dispose()
    Remove-Variable senhaApp -ErrorAction SilentlyContinue
    if (Test-Path -LiteralPath $temp) { Remove-Item -LiteralPath $temp -Recurse -Force }
}
