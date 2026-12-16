# T06 — Módulos transversais obrigatórios (prova de frequência, Janeiro de 2027)

| Campo | Valor |
|---|---|
| Recebida em | 2026-12-14 |
| Prazo | Prova de frequência, Janeiro de 2027 |
| Forma de entrega | GitHub + execução local no Tomcat |
| Milestone | Entrega final |
| Issue-mãe | #18 |
| Branch(es) | `feature/16-plataforma-completa` (PR #17) |
| Tag de entrega | `v1.0.0` |
| Estado | Entregue (v1.0.0 — pronta para a prova de Janeiro de 2027) |

## Enunciado (literal)

> UNIVERSIDADE GREGÓRIO SEMEDO — FACULDADE DE ENGENHARIA E NOVAS TECNOLOGIAS
> CURSO: ENGINF / INFGEST · DISCIPLINA: PROGRAMAÇÃO IV · PROFESSOR: MSc. EDUARDO VATUVA
>
> Itens transversais e obrigatórios que devem constar em qualquer projecto, como requisito para a prova de
> frequência no Mês de Janeiro de 2027.
>
> **Módulo de autenticação e segurança:** registo, login e controlo de acessos.
>
> **Módulo de administração:** gestão de utilizadores, perfis e permissões.
>
> **Módulo de gestão operacional:** registo, consulta, actualização e acompanhamento dos processos (progresso).

## Requisitos e como ficaram

Na Plataforma SoS, o "processo" do módulo operacional é o **processo de um sistema de colega**: submissão,
validação, aprovação, implantação e monitorização.

| ID | Requisito | Estado | Onde |
|---|---|---|---|
| T06-R1 | Registo de utilizadores | feito (T05) | `RegistoServlet`, `ContaService.registar` |
| T06-R2 | Login e sessão segura | feito (T04) | `LoginServlet`, `AutenticacaoService`, `PasswordHasher`, `Csrf` |
| T06-R3 | Controlo de acessos por permissão | feito | `AuthFilter` exige uma permissão por área e relê-as da BD em cada pedido |
| T06-R4 | Gestão de utilizadores: criar, consultar, pesquisar, editar, mudar de perfil, activar, bloquear, eliminar, repor password | feito | `AdminContasServlet`, `ContaService`, `admin-contas.jsp`, `admin-conta-form.jsp` |
| T06-R5 | Gestão de perfis | feito | `AdminPerfisServlet`, `PerfilService`, `PerfilDAO`, tabela `perfis` |
| T06-R6 | Gestão de permissões (matriz perfil × permissão) | feito | `Permissao`, tabela `perfil_permissoes`, `admin-perfis.jsp` |
| T06-R7 | Registo de processos | feito (T05) | `AutorSubmeterServlet`, `SubmissaoService` |
| T06-R8 | Consulta de processos: pesquisa e filtro por estado | feito | `SistemaDAO.pesquisar`, listas de autor e de administrador |
| T06-R9 | Actualização de processos: editar dados e submeter nova versão | feito | `AutorSistemasServlet` (`/editar`), `SubmissaoService.actualizarDados` |
| T06-R10 | Acompanhamento do progresso: barra, etapas e histórico de eventos | feito | `Sistema.getProgresso/getEtapas`, `EventoDAO`, `Eventos`, `partials/progresso.jsp`, `partials/historico.jsp` |

## Permissões e perfis

| Permissão | O que permite |
|---|---|
| `CONTAS_GERIR` | gerir utilizadores (`/admin/contas`) |
| `PERFIS_GERIR` | gerir perfis e permissões (`/admin/perfis`) |
| `SISTEMAS_SUBMETER` | submeter e acompanhar os seus sistemas (`/autor/*`) |
| `SISTEMAS_GERIR` | aprovar, implantar, parar, iniciar, recarregar e remover qualquer sistema (`/admin/sistemas`) |
| `AUDITORIA_VER` | ver o registo de auditoria (`/admin/auditoria`) |

Perfis de origem: **ADMIN** (todas as permissões, fixo) e **AUTOR** (`SISTEMAS_SUBMETER`, editável). O administrador cria outros
perfis (ex.: um "Monitor" só com `AUDITORIA_VER`).

## Decisões

- **O perfil ADMIN é fixo e tem sempre todas as permissões,** e a plataforma recusa bloquear, despromover ou eliminar o
  **último administrador activo** (e ninguém bloqueia ou elimina a própria conta): assim nunca se perde o acesso.
- **As permissões valem no pedido seguinte:** o filtro lê o perfil e as permissões da BD em cada pedido, por isso retirar uma
  permissão ou bloquear uma conta não espera que a sessão expire.
- **Migração:** a coluna `utilizadores.papel` deixou de ser um `ENUM` e passou a chave estrangeira de `perfis.codigo`;
  `infra/Esquema` converte uma BD antiga ao arrancar (testado sobre uma BD já existente).
- **Eliminar utilizadores:** só sem sistemas associados; caso contrário, bloquear.
- O histórico regista as mudanças de saúde (não um evento por minuto).

## Critérios de aceitação

- [x] Um perfil novo, com só algumas permissões, só acede ao que as permissões permitem.
- [x] Remover uma permissão a um perfil tira o acesso a esse perfil de imediato.
- [x] O administrador cria, edita, muda o perfil, bloqueia e elimina utilizadores; nunca fica sem administrador activo.
- [x] O autor edita os dados do seu sistema e vê o progresso e o histórico de eventos.
- [x] As listas de sistemas e de utilizadores têm pesquisa e filtro.
- [x] `scripts/testar-plataforma.sh`: 90 verificações OK, 0 falhadas.

## Notas para a defesa

- **RBAC (controlo de acesso por perfis):** o utilizador tem um perfil; o perfil tem permissões; cada área exige uma permissão. É mais
  flexível do que `if (papel == ADMIN)`, porque se criam perfis novos sem mudar o código.
- **Porque reler a BD em cada pedido?** Para que uma decisão do administrador (bloquear, retirar permissão) tenha efeito
  imediato. O custo é uma consulta por pedido, aceitável para uma turma.
- **Limitação conhecida:** o `AuthFilter` faz duas consultas por pedido autenticado (conta e permissões); sem cache.

## Registo

| Data | O que foi feito |
|---|---|
| 2026-12-14 | Ficha criada com o enunciado do professor e o cruzamento com o código existente |
| 2026-12-14 | Perfis, permissões, gestão de utilizadores, edição de processos, filtros, progresso e histórico implementados e testados |
