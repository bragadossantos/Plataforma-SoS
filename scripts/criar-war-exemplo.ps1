<#
.SYNOPSIS
  Gera os .war de exemplo (pasta exemplos\) em target\exemplos\, para testar a submissão na plataforma.
  demo-colega.war   -> válido; deve ser aprovado e implantado em /demo-colega/
  colega-javax.war  -> errado de propósito (javax.servlet); a validação deve rejeitá-lo
#>
$ErrorActionPreference = 'Stop'
$raiz = Split-Path -Parent $PSScriptRoot
$saida = Join-Path $raiz 'target\exemplos'
New-Item -ItemType Directory -Force $saida | Out-Null

# O jar vem com o JDK; se não estiver no PATH, procura-se ao lado do java.
$jar = (Get-Command jar -ErrorAction SilentlyContinue).Source
if (-not $jar -and $env:JAVA_HOME) { $jar = Join-Path $env:JAVA_HOME 'bin\jar.exe' }
if (-not $jar) {
    $java = (Get-Command java -ErrorAction Stop).Source
    $jar = Join-Path (Split-Path $java) 'jar.exe'
}
if (-not (Test-Path $jar)) { throw 'jar.exe não encontrado (instala o JDK e define JAVA_HOME).' }

foreach ($pasta in Get-ChildItem (Join-Path $raiz 'exemplos') -Directory) {
    $ficheiro = Join-Path $saida ($pasta.Name + '.war')
    if (Test-Path $ficheiro) { Remove-Item $ficheiro -Force }
    & $jar --create --file $ficheiro -C $pasta.FullName .
    if ($LASTEXITCODE -ne 0) { throw "Falhou a criação de $ficheiro" }
    Write-Host "[sos] $ficheiro"
}
