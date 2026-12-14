# T04 — Avaliação 4: Ecrã de login da plataforma

| Campo | Valor |
|---|---|
| Recebida em | 2026-11-26 |
| Prazo | 2026-11-26 (conta como avaliação do dia) |
| Forma de entrega | GitHub + demonstração no navegador (Tomcat) |
| Milestone | Avaliação 4 |
| Issue-mãe | #11 |
| Branch(es) | `feature/11-avaliacao4-login` |
| Tag de entrega | *a definir* |
| Estado | Em curso |

## Enunciado (literal)

> **Pedido do aluno, não texto do professor:** elaborar a página de login da plataforma, criar dados e
> credenciais para testar o acesso, com tudo contextualizado e de acesso fácil: "uma tela simples mas
> robusta, com a descrição dos sistemas e dados certos e contextualizados". Colocar em execução no
> Tomcat e levar o fluxo até ao painel inicial. Adaptar as classes `UserDTO` e `UserDAO`.

## Requisitos extraídos

| ID | Requisito | Tipo | Já existe? | Onde / Issue |
|---|---|---|---|---|
| **T04-R1** | Página de login com a descrição da plataforma e formulário simples | funcional | sim | `WEB-INF/views/login.jsp`, `static/css/base.css` / #12 |
| **T04-R2** | Autenticação com contas de teste, hash de password, sessão e CSRF (RF02) | funcional | sim | `LoginServlet`, `AutenticacaoService`, `PasswordHasher`, `Csrf` / #13 |
| **T04-R3** | Painel inicial depois do login, logout e protecção por `Filter` (RF04, em parte) | funcional | sim | `PainelServlet`, `LogoutServlet`, `AuthFilter`, `painel.jsp` / #14 |
| **T04-R4** | Executar no Tomcat e testar o acesso | técnico | sim | Tomcat 10 em `http://localhost:8081` / #15 |
| T04-R5 | Adaptar `UserDTO` e `UserDAO` ao login (*pedido durante a tarefa*) | técnico | parcial | `UserDTO.semSenha()`, `UserDAO.procurarPorIdentificador`, `docs/sql/T04-sos.sql` / #13 |

## Decisões

- **Contas na base de dados (actualizado na T05).** Na entrega do login as contas estavam em memória
  porque o MySQL do sistema recusava as credenciais. Hoje vivem na tabela `utilizadores` (MySQL), lidas pelo
  `UserDAO`; só os **hashes PBKDF2** existem no código/repositório (`infra/Esquema`) e as passwords em texto
  foram entregues ao aluno fora do repositório.
- **Mensagem única para "conta inexistente" e "password errada"**, e o mesmo tempo de resposta nos dois
  casos, para não revelar que contas existem.
- **Conta inactiva** só é revelada a quem sabe a password.
- **Bloqueio** de 5 min depois de 5 falhas seguidas no mesmo identificador (em memória).
- **Sessão:** novo identificador depois do login (anti-fixação), 30 min de inactividade, cookie `HttpOnly`,
  páginas protegidas sem cache (`no-store`).
- **CSRF:** token por sessão em todos os formulários POST (login e logout).

## Dúvidas para confirmar

- [ ] Texto exacto do enunciado e critérios de avaliação do professor.
- [ ] Credenciais correctas do MySQL, para ligar as contas à BD.

## Critérios de aceitação (como provo que está feito)

- [x] T04-R1: abrir `/login` e ver a descrição da plataforma e o formulário.
- [x] T04-R2: password errada dá erro; password certa entra; conta inactiva não entra; 5 falhas bloqueiam.
- [x] T04-R3: sem login, `/painel` redireciona para `/login`; depois de sair, o painel deixa de abrir.
- [x] T04-R4: fluxo completo testado em Tomcat 10 (roteiro de testes com `curl`).
- [x] T04-R5: login a partir do MySQL, testado em `scripts/testar-plataforma.sh`.

## Notas para a defesa

- **Porque PBKDF2?** Faz a password passar milhares de vezes por um hash com sal, por isso adivinhar
  passwords roubadas é lento. Já vem no JDK, não precisa de biblioteca.
- **O que é o token CSRF?** Um valor aleatório na sessão que tem de voltar no formulário; um site de
  terceiros não o conhece, por isso não consegue submeter o formulário por nós.
- **Fixação de sessão:** mudar o identificador da sessão no login impede que alguém use um
  identificador que combinou antes com a vítima.
- Limitações conhecidas: o bloqueio por tentativas perde-se ao reiniciar; sem HTTPS em desenvolvimento.

## Registo

| Data | O que foi feito |
|---|---|
| 2026-11-26 | Login, painel, logout, filtro, hash, CSRF; testado em Tomcat 10 na porta 8081 |
