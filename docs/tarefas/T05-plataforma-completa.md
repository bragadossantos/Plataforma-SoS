# T05 — Entrega final: plataforma completa

| Campo | Valor |
|---|---|
| Recebida em | 2026-12-14 |
| Prazo | 2026-12-14 (entrega e avaliação no mesmo dia) |
| Forma de entrega | GitHub + execução local no Tomcat |
| Milestone | Entrega final |
| Issue-mãe | #16 |
| Branch(es) | `feature/16-plataforma-completa` |
| Tag de entrega | *a definir* |
| Estado | Pronta para entrega (a aguardar as instruções finais do professor) |

## Enunciado

> **Pedido do aluno, não texto do professor:** terminar o projecto, deixá-lo pronto a executar a 100% na
> máquina local, pronto para deploy e a receber os sistemas dos outros colegas para testar, com a ligação à
> base de dados feita. As instruções finais do professor chegam depois e serão aplicadas por cima.

## Requisitos (de `docs/REQUISITOS.md`, prioridade M, mais S e C baratos)

| ID | Requisito | Estado | Onde |
|---|---|---|---|
| T05-R1 | Ligação MySQL: configuração, esquema e dados iniciais automáticos | feito | `util/Config`, `util/Db` (JNDI + `sos.properties`), `infra/Esquema`, `db/schema.sql` |
| T05-R2 | RF01 registo · RF03 aprovação · RF04 papéis por filtro · RF05 reset de password | feito | `RegistoServlet`, `ContaService`, `AdminContasServlet`, `AuthFilter` |
| T05-R3 | RF10, RF11, RF12 portal, detalhe, pesquisa e filtro | feito | `PortalServlet`, `SistemaPublicoServlet` |
| T05-R4 | RF20, RF21, RF24, RF13 submissão, validação V1–V8, novas versões, sistemas externos | feito | `AutorSubmeterServlet`, `SubmissaoService`, `ValidadorWar` |
| T05-R5 | RF22, RF23 aprovação, deploy, parar, iniciar, recarregar e remover (Tomcat Manager) | feito | `DeployService`, `TomcatManagerClient`, `AdminSistemasServlet` |
| T05-R6 | RF30, RF31 monitorização periódica e estado no portal | feito | `MonitorSaude` |
| T05-R7 | RF33 auditoria · RF26 base de dados do colega | feito | `Auditar`, `AdminAuditoriaServlet`, `BaseDadosColegaService` |
| T05-R8 | Execução local: scripts, documentação e sistemas de exemplo | feito | `scripts/`, `exemplos/`, `README.md` |

Fora do âmbito desta entrega (S/C do `REQUISITOS.md`): RF14 estatísticas de acessos, RF25 rollback para a
versão anterior, RF32 sincronizar o estado com `/manager/text/list`.

## Decisões

- **Sem depender do MySQL do sistema.** O MySQL `MySQL80` do computador tem palavra-passe desconhecida; o
  projecto usa um MySQL próprio (porta 3317, longe da 3307 que o XAMPP costuma usar) criado por `scripts/sos.ps1`. Em produção basta apontar `db.url`.
- **Configuração fora do código e do Git:** `~/.sos/sos.properties` (gerado), variáveis `SOS_*` ou JNDI.
- **Contas na BD** (`utilizadores`), password com PBKDF2, estado PENDENTE/ACTIVO/BLOQUEADO. O filtro relê a
  conta em cada pedido, por isso bloquear uma conta tem efeito imediato.
- **Um sistema de colega nunca toca no `ROOT`:** `TomcatManagerClient` recusa slugs reservados e o
  validador impede-os na submissão.
- **O script `.sql` do colega corre com um utilizador MySQL limitado à base `sos_<slug>`**, não como root.
- O `index.jsp` da T01 foi substituído pelo portal; a demonstração do `UserDTO` e as telas do professor
  continuam em `/users` e `/list` (ligadas no rodapé).

## Limitações conhecidas

- O monitor de saúde corre numa única thread e a ligação à BD é aberta por operação (sem *pool*): adequado a
  uma turma, não a milhares de utilizadores.
- O bloqueio por tentativas falhadas de login está em memória (perde-se ao reiniciar).
- Sem HTTPS em desenvolvimento (na VM usar Nginx, ver `INSTALACAO-E-DEPLOY.md`).
- O script `.sql` do colega é dividido por `;` no fim de linha; não suporta `DELIMITER` (procedimentos).
- Tomcat 8.5 do XAMPP (porta 8080) não serve: o projecto exige Tomcat 10 (`jakarta.*`).

## Critérios de aceitação

- [x] `.\scripts\sos.ps1 tudo` deixa a plataforma a correr em http://localhost:8081/.
- [x] `scripts/testar-plataforma.sh` (com `TESTAR_BD=1`): 52 verificações OK, 0 falhadas.
- [x] Um `.war` válido é submetido, validado, aprovado, implantado em `/<slug>/` e aparece "No ar" no portal.
- [x] Um `.war` com `javax.servlet` é rejeitado pela validação.
- [x] Contas pendentes e bloqueadas não entram; autores não acedem a `/admin`.

## Registo

| Data | O que foi feito |
|---|---|
| 2026-12-14 | Integradas as branches T03 e T04 na branch `feature/16-plataforma-completa` |
| 2026-12-14 | Plataforma completa implementada e testada ponta-a-ponta em Tomcat 10 com MySQL 8 |
