#!/bin/bash
# Teste ponta-a-ponta da Plataforma SoS contra um servidor a correr (por omissão http://localhost:8081).
# Uso (Git Bash):  ADMIN_PASS='...' AUTOR_PASS='...' ./scripts/testar-plataforma.sh
# Pré-requisito: .\scripts\sos.ps1 tudo   e   .\scripts\criar-war-exemplo.ps1
# Cria contas/sistemas de teste com sufixo aleatório (não mexe nas contas de demonstração, excepto
# aprovar a nova conta de teste).
U=${URL:-http://localhost:8081}
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
TMP="$(mktemp -d)"; trap 'rm -rf "$TMP"' EXIT
S=$((RANDOM % 9000 + 1000))
PASSA=0; FALHA=0

ok()  { if [ "$2" = "$3" ]; then echo "OK    $1"; PASSA=$((PASSA+1)); else echo "FALHA $1 (esperado '$3', obtido '$2')"; FALHA=$((FALHA+1)); fi; }
tem() { if echo "$2" | grep -q -- "$3"; then echo "OK    $1"; PASSA=$((PASSA+1)); else echo "FALHA $1 (não contém '$3')"; FALHA=$((FALHA+1)); fi; }
csrf() { grep -o 'name="_csrf" value="[^"]*"' | head -1 | sed 's/.*value="//;s/"$//'; }
codigo() { curl -s -o /dev/null -w '%{http_code}' "$@"; }

# $1 = ficheiro de cookies; faz login com $2 / $3
entrar() {
  local jar="$1"; rm -f "$jar"
  local t; t=$(curl -s -c "$jar" -b "$jar" "$U/login" | csrf)
  codigo -c "$jar" -b "$jar" --data-urlencode "_csrf=$t" --data-urlencode "identificador=$2" --data-urlencode "password=$3" "$U/login"
}
token() { curl -s -b "$1" -c "$1" "$2" | csrf; }

for f in demo-colega colega-javax; do
  [ -f "$RAIZ/target/exemplos/$f.war" ] || { echo "Falta target/exemplos/$f.war: corre  .\\scripts\\criar-war-exemplo.ps1"; exit 2; }
done
echo "== Servidor: $U"
for i in $(seq 1 30); do [ "$(codigo $U/)" = 200 ] && break; sleep 2; done
ok "portal público abre" "$(codigo $U/)" 200
tem "portal mostra o título" "$(curl -s $U/)" "Sistemas da turma"
ok "página de registo abre" "$(codigo $U/registo)" 200
ok "área do autor exige login" "$(codigo $U/autor/sistemas)" 302
ok "área de admin exige login" "$(codigo $U/admin/contas)" 302
ok "caminho inexistente dá 404" "$(codigo $U/nao-existe-$S)" 404

echo "== Registo e aprovação"
EMAIL="teste$S@isptec.co.ao"; PASS="Teste-$S-pw"
JA="$TMP/anon.txt"; T=$(curl -s -c "$JA" -b "$JA" $U/registo | csrf)
ok "registo sem token CSRF é recusado" "$(codigo -b "$JA" -d "nome=X" $U/registo)" 403
ok "registo com passwords diferentes dá 400" "$(codigo -c "$JA" -b "$JA" --data-urlencode "_csrf=$T" -d "nome=Aluno Teste&numeroEstudante=T$S&email=$EMAIL&password=$PASS&confirmacao=outra" $U/registo)" 400
T=$(token "$JA" $U/registo)
ok "registo válido redireciona" "$(codigo -c "$JA" -b "$JA" --data-urlencode "_csrf=$T" -d "nome=Aluno Teste&numeroEstudante=T$S&email=$EMAIL&password=$PASS&confirmacao=$PASS" $U/registo)" 302
T=$(token "$JA" $U/registo)
ok "registo repetido dá 400" "$(codigo -c "$JA" -b "$JA" --data-urlencode "_csrf=$T" -d "nome=Aluno Teste&numeroEstudante=T$S&email=$EMAIL&password=$PASS&confirmacao=$PASS" $U/registo)" 400
ok "conta pendente não entra" "$(entrar "$TMP/p.txt" "$EMAIL" "$PASS")" 403

JADM="$TMP/adm.txt"
ok "login do administrador" "$(entrar "$JADM" 2024001 "$ADMIN_PASS")" 302
tem "painel do admin mostra estatísticas" "$(curl -s -b "$JADM" $U/painel)" "contas por aprovar"
CONTAS=$(curl -s -b "$JADM" $U/admin/contas)
tem "admin vê a conta pendente" "$CONTAS" "$EMAIL"
IDCONTA=$(echo "$CONTAS" | tr '\n' ' ' | grep -o "$EMAIL.*" | grep -o 'name="id" value="[0-9]*"' | head -1 | grep -o '[0-9]*')
T=$(echo "$CONTAS" | csrf)
ok "admin aprova a conta" "$(codigo -b "$JADM" -c "$JADM" --data-urlencode "_csrf=$T" -d "id=$IDCONTA&accao=aprovar" $U/admin/contas)" 302
JAUT="$TMP/aut.txt"
ok "conta aprovada entra" "$(entrar "$JAUT" "T$S" "$PASS")" 302
ok "autor não acede a /admin" "$(codigo -b "$JAUT" $U/admin/contas)" 403

echo "== Submissão de sistemas"
SLUG="demo-$S"
submeter() { # slug war nome  -> código HTTP; cabeçalho Location em $TMP/loc
  local t; t=$(token "$JAUT" $U/autor/submeter)
  curl -s -o /dev/null -D "$TMP/loc" -w '%{http_code}' -b "$JAUT" -c "$JAUT" \
    -F "_csrf=$t" -F "tipo=INTERNO" -F "slug=$1" -F "nome=$3" -F "descricao=Sistema de teste automático da plataforma." \
    -F "categoria=Educação" -F "autores=Aluno Teste (T$S)" -F "demoCredenciais=admin / admin123" -F "war=@$2" \
    ${SQLFILE:+-F} ${SQLFILE:+"sql=@$SQLFILE"} "$U/autor/submeter"
}
ok "submissão sem token CSRF é recusada" "$(curl -s -o /dev/null -w '%{http_code}' -b "$JAUT" -F "slug=x$S" -F "nome=x" -F "war=@$RAIZ/target/exemplos/demo-colega.war" $U/autor/submeter)" 403
ok "slug reservado é recusado" "$(submeter manager "$RAIZ/target/exemplos/demo-colega.war" "Reservado")" 400
ok "ficheiro que não é .war é recusado" "$(submeter "xx-$S" "$RAIZ/README.md" "Falso")" 400
ok "submissão do .war válido" "$(submeter "$SLUG" "$RAIZ/target/exemplos/demo-colega.war" "Demo Colega $S")" 302
IDSIS=$(grep -i '^location' "$TMP/loc" | grep -o '[0-9]*' | tail -1)
DET=$(curl -s -b "$JAUT" $U/autor/sistemas/$IDSIS)
tem "relatório: Jakarta OK" "$DET" "Jakarta EE"
tem "estado: validado, à espera de aprovação" "$DET" "Validado, à espera de aprovação"
ok "slug repetido é recusado" "$(submeter "$SLUG" "$RAIZ/target/exemplos/demo-colega.war" "Outra vez")" 400
ok "sistema ainda não está no portal" "$(curl -s $U/ | grep -c "Demo Colega $S")" 0

SLUGJ="javax-$S"
ok "submissão do .war com javax" "$(submeter "$SLUGJ" "$RAIZ/target/exemplos/colega-javax.war" "Colega Javax $S")" 302
IDJ=$(grep -i '^location' "$TMP/loc" | grep -o '[0-9]*' | tail -1)
tem "validação rejeita o .war com javax" "$(curl -s -b "$JAUT" $U/autor/sistemas/$IDJ)" "Rejeitado"

echo "== Aprovação e deploy (Tomcat Manager)"
ok "autor não pode aprovar" "$(codigo -b "$JAUT" -d "accao=aprovar" $U/admin/sistemas/$IDSIS)" 403
ADET=$(curl -s -b "$JADM" $U/admin/sistemas/$IDSIS)
IDVERSAO=$(echo "$ADET" | grep -o 'name="versao" value="[0-9]*"' | head -1 | grep -o '[0-9]*')
T=$(echo "$ADET" | csrf)
ok "admin aprova e implanta" "$(codigo -b "$JADM" -c "$JADM" --data-urlencode "_csrf=$T" -d "accao=aprovar&versao=$IDVERSAO" $U/admin/sistemas/$IDSIS)" 302
ADET=$(curl -s -b "$JADM" $U/admin/sistemas/$IDSIS)
tem "mensagem de deploy ok" "$ADET" "implantada em"
ok "o sistema do colega responde em /$SLUG/" "$(codigo $U/$SLUG/)" 200
tem "conteúdo do sistema implantado" "$(curl -s $U/$SLUG/)" "deploy feito pela Plataforma SoS"
ok "/health do sistema do colega" "$(curl -s $U/$SLUG/health | tr -d '\r\n ')" "OK"
tem "aparece no portal" "$(curl -s $U/)" "Demo Colega $S"
PUB=$(curl -s $U/sistemas/$SLUG)
tem "página de detalhe pública" "$PUB" "Demo Colega $S"
tem "credenciais de demonstração visíveis" "$PUB" "admin123"
echo "   (a aguardar a verificação de saúde...)"
for i in $(seq 1 20); do
  curl -s $U/sistemas/$SLUG | grep -q "No ar" && break; sleep 3
done
tem "monitorização: estado No ar" "$(curl -s $U/sistemas/$SLUG)" "No ar"

echo "== Ciclo de vida"
accao() { local t; t=$(curl -s -b "$JADM" $U/admin/sistemas/$IDSIS | csrf); codigo -b "$JADM" -c "$JADM" --data-urlencode "_csrf=$t" -d "accao=$1" $U/admin/sistemas/$IDSIS; }
ok "admin pára o sistema" "$(accao parar)" 302
ok "sistema parado deixa de responder" "$(codigo $U/$SLUG/)" 404
tem "portal mostra Parado" "$(curl -s $U/)" "Parado"
ok "admin inicia o sistema" "$(accao iniciar)" 302
ok "sistema volta a responder" "$(codigo $U/$SLUG/)" 200
ok "admin recarrega o sistema" "$(accao recarregar)" 302

if [ "${TESTAR_BD:-0}" = 1 ]; then
  echo "== Base de dados do colega (RF26; deixa a base sos_bd_$S no MySQL)"
  printf 'CREATE TABLE exemplo (id INT PRIMARY KEY, nome VARCHAR(50));\nINSERT INTO exemplo VALUES (1, %s);\n' "'ok'" > "$TMP/exemplo.sql"
  SQLFILE="$TMP/exemplo.sql"
  ok "submissão com script .sql" "$(submeter "bd-$S" "$RAIZ/target/exemplos/demo-colega.war" "Com BD $S")" 302
  unset SQLFILE
  IDBD=$(grep -i '^location' "$TMP/loc" | grep -o '[0-9]*' | tail -1)
  T=$(curl -s -b "$JADM" $U/admin/sistemas/$IDBD | csrf)
  codigo -b "$JADM" -c "$JADM" --data-urlencode "_csrf=$T" -d "accao=criar-bd" $U/admin/sistemas/$IDBD >/dev/null
  RES=$(curl -s -b "$JADM" $U/admin/sistemas/$IDBD)
  tem "base criada para o sistema" "$RES" "sos_bd_$S criada"
  tem "script .sql executado com o utilizador limitado" "$RES" "executado (2 instruções)"
fi

echo "== Auditoria"
AUD=$(curl -s -b "$JADM" $U/admin/auditoria)
tem "auditoria regista a submissão" "$AUD" "SUBMISSAO"
tem "auditoria regista o deploy" "$AUD" "SISTEMA_APROVAR"

echo "== Limpeza"
ok "admin remove o sistema" "$(accao remover)" 302
ok "sistema removido deixa de responder" "$(codigo $U/$SLUG/)" 404
ok "sistema removido sai do portal" "$(curl -s $U/ | grep -c "Demo Colega $S")" 0
T=$(curl -s -b "$JADM" $U/admin/contas | csrf)
codigo -b "$JADM" -c "$JADM" --data-urlencode "_csrf=$T" -d "id=$IDCONTA&accao=bloquear" $U/admin/contas >/dev/null
ok "conta de teste bloqueada deixa de entrar" "$(entrar "$TMP/b.txt" "T$S" "$PASS")" 403

echo
echo "Resultado: $PASSA verificações OK, $FALHA falhadas."
[ "$FALHA" -eq 0 ]
