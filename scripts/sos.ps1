<#
.SYNOPSIS
  Ambiente local da Plataforma SoS: MySQL próprio (porta 3317), Tomcat 10 próprio com o Manager activo,
  build e deploy do ROOT.war. Tudo fica em %USERPROFILE%\.sos (fora do repositório e do Git).

.EXAMPLE
  .\scripts\sos.ps1 tudo          # prepara a BD, compila, implanta e arranca (1.ª vez e sempre)
  .\scripts\sos.ps1 estado        # o que está a correr
  .\scripts\sos.ps1 parar         # pára o Tomcat e a BD
  .\scripts\sos.ps1 tudo -Porta 8080
#>
param(
    [Parameter(Position = 0)]
    [ValidateSet('tudo', 'bd', 'compilar', 'tomcat', 'parar', 'estado')]
    [string]$Accao = 'tudo',
    [int]$Porta = 8081,
    [int]$PortaBd = 3317
)

$ErrorActionPreference = 'Stop'
$Raiz = Split-Path -Parent $PSScriptRoot
$Casa = Join-Path $env:USERPROFILE '.sos'
$DadosBd = Join-Path $Casa 'mysql-dados'
$BaseTomcat = Join-Path $Casa 'tomcat'
$Config = Join-Path $Casa 'sos.properties'
$SegredoRoot = Join-Path $Casa 'mysql-root.txt'

function Escrever($texto) { Write-Host "[sos] $texto" }

function Nova-Senha {
    $alfabeto = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789'.ToCharArray()
    -join (1..20 | ForEach-Object { $alfabeto | Get-Random })
}

# Programas nativos (mysqld, mysql, mvn) escrevem avisos no stderr; isso não é um erro do script.
function Executar([string]$programa, [string[]]$argumentos) {
    $anterior = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        $saida = & $programa @argumentos 2>&1 | ForEach-Object { "$_" }
        return [pscustomobject]@{ Codigo = $LASTEXITCODE; Saida = ($saida -join "`n") }
    } finally { $ErrorActionPreference = $anterior }
}

function Porta-Aberta([int]$porta) {
    $c = New-Object Net.Sockets.TcpClient
    try { $c.Connect('127.0.0.1', $porta); return $true } catch { return $false } finally { $c.Close() }
}

function Ler-Config {
    $r = @{}
    if (Test-Path $Config) {
        Get-Content $Config -Encoding UTF8 | Where-Object { $_ -match '^\s*[^#=\s][^=]*=' } | ForEach-Object {
            $i = $_.IndexOf('='); $r[$_.Substring(0, $i).Trim()] = $_.Substring($i + 1).Trim()
        }
    }
    return $r
}

function Gravar-Config($valores) {
    $linhas = @('# Configuracao local da Plataforma SoS. NAO versionar (contem passwords).')
    foreach ($k in ($valores.Keys | Sort-Object)) { $linhas += "$k=$($valores[$k])" }
    # UTF-8 sem BOM: o Java le este ficheiro e o BOM ficaria colado à primeira linha.
    [IO.File]::WriteAllLines($Config, $linhas, (New-Object Text.UTF8Encoding($false)))
}

# Confirma que o servidor da porta é o NOSSO (pela pasta de dados) antes de lhe dar ordens. Portas como a 3307
# são muitas vezes usadas pelo MySQL do XAMPP, e nunca se pode criar bases nem mudar passwords noutro servidor.
function Servidor-EhNosso {
    $mysql = Join-Path (Achar-Mysql) 'bin\mysql.exe'
    $env:MYSQL_PWD = if (Test-Path $SegredoRoot) { (Get-Content $SegredoRoot -Raw).Trim() } else { '' }
    $r = Executar $mysql @('--protocol=tcp', '-h127.0.0.1', "-P$PortaBd", '-uroot', '-N', '-B', '-e', 'SELECT @@datadir')
    $env:MYSQL_PWD = $null
    if ($r.Codigo -ne 0) { return $false }
    $obtido = ($r.Saida.Trim() -replace '/', '\').TrimEnd('\')
    return $obtido -ieq $DadosBd.TrimEnd('\')
}

function Achar-Mysql {
    $pastas = @(Get-ChildItem 'C:\Program Files\MySQL' -Directory -Filter 'MySQL Server*' -ErrorAction SilentlyContinue)
    if ($pastas.Count -eq 0) { throw 'MySQL Server não encontrado em C:\Program Files\MySQL.' }
    # O projecto é para MySQL 8; só se usa outra versão se não houver a 8.
    $oito = $pastas | Where-Object { $_.Name -like '*8.*' } | Select-Object -First 1
    if ($oito) { return $oito.FullName }
    return ($pastas | Sort-Object Name | Select-Object -First 1).FullName
}

function Iniciar-Bd {
    New-Item -ItemType Directory -Force $Casa | Out-Null
    $base = Achar-Mysql
    $mysqld = Join-Path $base 'bin\mysqld.exe'
    $mysql = Join-Path $base 'bin\mysql.exe'
    $primeira = -not (Test-Path (Join-Path $DadosBd 'mysql'))

    if ($primeira) {
        Escrever 'A inicializar a base de dados própria (só na primeira vez)...'
        # Uma inicialização interrompida deixa a pasta a meio; recomeça-se do zero (a pasta é só nossa).
        if (Test-Path $DadosBd) { Remove-Item $DadosBd -Recurse -Force }
        $r = Executar $mysqld @('--initialize-insecure', "--basedir=$base", "--datadir=$DadosBd", '--console')
        if ($r.Codigo -ne 0) { throw "Falhou a inicialização do MySQL próprio:`n$($r.Saida)" }
    }

    $ocupada = Porta-Aberta $PortaBd
    if ($ocupada -and ($primeira -or -not (Servidor-EhNosso))) {
        throw "A porta $PortaBd já está ocupada por outro servidor MySQL (por exemplo o do XAMPP). Não lhe toco. Usa outra porta: .\scripts\sos.ps1 tudo -PortaBd 3318"
    }
    if (-not $ocupada) {
        Escrever "A arrancar o MySQL próprio na porta $PortaBd..."
        Start-Process -FilePath $mysqld -WindowStyle Hidden `
            -ArgumentList @("--basedir=`"$base`"", "--datadir=`"$DadosBd`"", "--port=$PortaBd", '--bind-address=127.0.0.1', '--mysqlx=OFF', '--console') `
            -RedirectStandardOutput (Join-Path $Casa 'mysql-saida.log') -RedirectStandardError (Join-Path $Casa 'mysql.log') | Out-Null
        for ($i = 0; $i -lt 60 -and -not (Porta-Aberta $PortaBd); $i++) { Start-Sleep 1 }
        if (-not (Porta-Aberta $PortaBd)) { throw "O MySQL não respondeu na porta $PortaBd. Ver $Casa\mysql.log" }
    }

    if ($primeira -or -not (Test-Path $Config)) {
        Escrever 'A criar a base "sos" e o utilizador da aplicação...'
        $senhaApp = Nova-Senha; $senhaRoot = Nova-Senha
        $sql = "CREATE DATABASE IF NOT EXISTS sos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci; " +
               "CREATE USER IF NOT EXISTS 'sos_app'@'localhost' IDENTIFIED BY '$senhaApp'; " +
               "CREATE USER IF NOT EXISTS 'sos_app'@'127.0.0.1' IDENTIFIED BY '$senhaApp'; " +
               "GRANT ALL ON sos.* TO 'sos_app'@'localhost'; GRANT ALL ON sos.* TO 'sos_app'@'127.0.0.1'; " +
               "ALTER USER 'root'@'localhost' IDENTIFIED BY '$senhaRoot';"
        $r = Executar $mysql @('--protocol=tcp', '-h127.0.0.1', "-P$PortaBd", '-uroot', '-e', $sql)
        if ($r.Codigo -ne 0) { throw "Não consegui criar a base e o utilizador:`n$($r.Saida)" }
        Set-Content -Path $SegredoRoot -Value $senhaRoot -Encoding ASCII

        $c = Ler-Config
        $c['db.url'] = "jdbc:mysql://localhost:$PortaBd/sos?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Africa/Luanda"
        $c['db.user'] = 'sos_app'
        $c['db.password'] = $senhaApp
        $c['uploads.dir'] = (Join-Path $Casa 'uploads') -replace '\\', '/'
        Gravar-Config $c
    }
    # Credenciais de administração: só a plataforma as usa, para criar a BD de cada sistema de colega (RF26).
    $c = Ler-Config
    if (-not $c['db.admin.password'] -and (Test-Path $SegredoRoot)) {
        $c['db.admin.url'] = "jdbc:mysql://localhost:$PortaBd/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Africa/Luanda"
        $c['db.admin.user'] = 'root'
        $c['db.admin.password'] = (Get-Content $SegredoRoot -Raw).Trim()
        Gravar-Config $c
    }
    Escrever "MySQL próprio a correr (porta $PortaBd)."
}

function Compilar {
    Escrever 'A compilar com Maven...'
    Push-Location $Raiz
    try {
        $r = Executar 'mvn' @('-q', '-B', 'clean', 'package')
        if ($r.Codigo -ne 0) { throw "mvn falhou:`n$($r.Saida)" }
    } finally { Pop-Location }
    # O "mvn clean" apaga target\, por isso os .war de exemplo (para testar a submissão) refazem-se aqui.
    try { & (Join-Path $PSScriptRoot 'criar-war-exemplo.ps1') | Out-Null } catch { Escrever "Aviso: não foram criados os .war de exemplo ($($_.Exception.Message))." }
}

function Preparar-Tomcat {
    $home_ = if ($env:CATALINA_HOME) { $env:CATALINA_HOME } else { 'C:\dev\tomcat10' }
    if (-not (Test-Path "$home_\bin\catalina.bat")) { throw "Tomcat não encontrado em $home_ (define CATALINA_HOME)." }
    foreach ($d in 'conf', 'logs', 'temp', 'work', 'webapps') { New-Item -ItemType Directory -Force (Join-Path $BaseTomcat $d) | Out-Null }

    $servidor = Join-Path $BaseTomcat 'conf\server.xml'
    if (-not (Test-Path $servidor)) {
        Copy-Item "$home_\conf\*" (Join-Path $BaseTomcat 'conf') -Recurse
        (Get-Content $servidor -Raw) -replace 'port="8080"', "port=`"$Porta`"" -replace 'port="8005"', "port=`"$($Porta + 100)`"" -replace 'port="8009"', "port=`"$($Porta + 200)`"" |
            Set-Content $servidor -Encoding UTF8
    }
    if (-not (Test-Path (Join-Path $BaseTomcat 'webapps\manager'))) {
        Copy-Item "$home_\webapps\manager" (Join-Path $BaseTomcat 'webapps\manager') -Recurse
    }

    $c = Ler-Config
    if (-not $c['tomcat.manager.password']) {
        $c['tomcat.manager.user'] = 'sos-deployer'
        $c['tomcat.manager.password'] = Nova-Senha
    }
    $c['tomcat.url'] = "http://localhost:$Porta"
    Gravar-Config $c

    $utilizadores = "<?xml version=`"1.0`" encoding=`"UTF-8`"?>`n<tomcat-users xmlns=`"http://tomcat.apache.org/xml`" version=`"1.0`">`n" +
        "  <user username=`"$($c['tomcat.manager.user'])`" password=`"$($c['tomcat.manager.password'])`" roles=`"manager-script`"/>`n</tomcat-users>`n"
    Set-Content (Join-Path $BaseTomcat 'conf\tomcat-users.xml') $utilizadores -Encoding UTF8
    return $home_
}

function Iniciar-Tomcat {
    $home_ = Preparar-Tomcat
    $guerra = Join-Path $Raiz 'target\ROOT.war'
    if (-not (Test-Path $guerra)) { throw 'target\ROOT.war não existe; corre primeiro "compilar".' }

    if (Porta-Aberta $Porta) {
        Escrever "Já há um servidor na porta $Porta; a actualizar o ROOT.war (o Tomcat recarrega sozinho)."
    }
    Copy-Item $guerra (Join-Path $BaseTomcat 'webapps\ROOT.war') -Force
    if (-not (Porta-Aberta $Porta)) {
        Escrever "A arrancar o Tomcat na porta $Porta..."
        $env:CATALINA_HOME = $home_; $env:CATALINA_BASE = $BaseTomcat
        Start-Process -FilePath "$home_\bin\catalina.bat" -ArgumentList 'run' -WindowStyle Hidden `
            -RedirectStandardOutput (Join-Path $BaseTomcat 'logs\saida.txt') -RedirectStandardError (Join-Path $BaseTomcat 'logs\erro.txt') | Out-Null
    }
    Escrever 'A esperar que a plataforma responda...'
    for ($i = 0; $i -lt 90; $i++) {
        try { if ((Invoke-WebRequest "http://localhost:$Porta/login" -UseBasicParsing -TimeoutSec 5).StatusCode -eq 200) { break } } catch { }
        Start-Sleep 2
    }
    Escrever "Pronto: http://localhost:$Porta/"
}

function Parar-Tudo {
    $home_ = if ($env:CATALINA_HOME) { $env:CATALINA_HOME } else { 'C:\dev\tomcat10' }
    if (Porta-Aberta $Porta) {
        $env:CATALINA_HOME = $home_; $env:CATALINA_BASE = $BaseTomcat
        Executar "$home_\bin\catalina.bat" @('stop') | Out-Null
        Escrever 'Tomcat parado.'
    }
    if ((Porta-Aberta $PortaBd) -and (Test-Path $SegredoRoot) -and (Servidor-EhNosso)) {
        $mysqladmin = Join-Path (Achar-Mysql) 'bin\mysqladmin.exe'
        $env:MYSQL_PWD = (Get-Content $SegredoRoot -Raw).Trim()
        Executar $mysqladmin @('--protocol=tcp', '-h127.0.0.1', "-P$PortaBd", '-uroot', 'shutdown') | Out-Null
        $env:MYSQL_PWD = $null
        Escrever 'MySQL próprio parado.'
    }
}

function Mostrar-Estado {
    Escrever ("MySQL próprio (porta $PortaBd): " + $(if (Porta-Aberta $PortaBd) { 'a correr' } else { 'parado' }))
    Escrever ("Tomcat (porta $Porta):          " + $(if (Porta-Aberta $Porta) { 'a correr' } else { 'parado' }))
    Escrever "Configuração: $Config"
}

switch ($Accao) {
    'bd'       { Iniciar-Bd }
    'compilar' { Compilar }
    'tomcat'   { Iniciar-Tomcat }
    'parar'    { Parar-Tudo }
    'estado'   { Mostrar-Estado }
    'tudo'     { Iniciar-Bd; Compilar; Iniciar-Tomcat }
}
