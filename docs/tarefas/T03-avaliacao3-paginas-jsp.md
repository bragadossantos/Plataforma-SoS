# T03 — Avaliação 3: Modelo de páginas JSP funcional

| Campo | Valor |
|---|---|
| Recebida em | 2026-11-23 |
| Prazo | *a confirmar* |
| Forma de entrega | GitHub + demonstração no navegador (Tomcat) |
| Milestone | Avaliação 3 |
| Issue-mãe | *por criar* |
| Branch(es) | *por criar* (`feature/<nº>-avaliacao3-paginas-jsp`) |
| Tag de entrega | *a definir* |
| Estado | Por iniciar — a aguardar confirmação do plano |

## Enunciado (literal)

> **A confirmar com o aluno.** O enunciado exacto do professor ainda não foi colado.
> Descrição dada pelo aluno: *"terceira avaliação: modelo de páginas JSP funcional"*, a partir do
> código do ficheiro [`Projecto_Servlet_JSP.txt`](../../Projecto_Servlet_JSP.txt).

## O que o ficheiro do professor contém

| Bloco no `Projecto_Servlet_JSP.txt` | Linhas | Pertence a |
|---|---|---|
| `User` (modelo) | 3–54 | T01/T02 (já feito como `UserDTO`) |
| `UserDAO` | 58–213 | T02 (já copiado em `ClasseDAO.java`) |
| `UserServlet.java` (controller) | 216–334 | necessário para as páginas funcionarem |
| `Error.jsp` | 336–353 | **T03** |
| `user-form.jsp` | 356–436 | **T03** |
| `user-list.jsp` | 439–515 | **T03** |
| Ficheiros do Eclipse (`.jsdtscope`, `org.eclipse.*`, `MANIFEST.MF`) | 518–593 | fora do âmbito (o projecto usa Maven) |

São **duas páginas funcionais** (lista e formulário) mais uma página de erro.

## Requisitos extraídos

| ID | Requisito | Tipo | Já existe? | Onde / Issue |
|---|---|---|---|---|
| **T03-R1** | Página de listagem (`user-list.jsp`): tabela de utilizadores, ligações Adicionar / Editar / Apagar | funcional | parcial | demo própria em [`usuarios.jsp`](../../src/main/webapp/WEB-INF/views/usuarios.jsp#L138) (só lista e adiciona; não é a do professor) |
| **T03-R2** | Página de formulário (`user-form.jsp`): serve para inserir e para editar | funcional | parcial | formulário de adicionar em [`usuarios.jsp#L173`](../../src/main/webapp/WEB-INF/views/usuarios.jsp#L173); não edita |
| **T03-R3** | Página de erro (`Error.jsp`) | funcional | não | — |
| **T03-R4** | Controller com as acções `/list`, `/new`, `/insert`, `/edit`, `/update`, `/delete` | técnico (*implícito*: sem ele as páginas não funcionam) | parcial | [`UserServlet.java`](../../src/main/java/ao/sos/hub/controller/UserServlet.java#L18) só tem `/users` e `/utilizadores` |
| **T03-R5** | Persistência das páginas: `User` + `UserDAO` + tabela `users` na BD `userdb` (*implícito*) | técnico | parcial | [`UserDAO.java`](../../src/main/java/ao/sos/hub/dao/UserDAO.java) usa a BD `sos`, tabela `utilizadores`, com campos diferentes |
| **T03-R6** | Correr no Tomcat e demonstrar no navegador | técnico | parcial | Tomcat 10 a correr em `:8081`; ver dúvida sobre a porta 8080 |
| **T03-R7** | Entregar no GitHub (issue, branch, PR) | documento/entrega | não | — |

## Adaptações obrigatórias ao copiar o código do professor

O código do professor foi escrito para Tomcat 8.5 / Java 1.8 (`javax.*`). Para correr no Tomcat 10.1 do projecto:

| Original | Problema | Correcção mínima |
|---|---|---|
| `import javax.servlet.*` | Tomcat 10 usa `jakarta.*` | trocar o prefixo |
| `USerDAO` (linhas 237 e 240) | erro de digitação, **não compila** | `UserDAO` |
| `e.get⏎Message()` (linhas 201–202) | quebra de linha no meio do nome, **não compila** | `e.getMessage()` |
| `uri="http://java.sun.com/jsp/jstl/core"` | JSTL 3.0 já não reconhece este URI | `uri="jakarta.tags.core"` |
| `<%=request.getContextPath()%>`, `<%=exception.getMessage()%>` | scriptlets proibidos pelo `AGENTS.md` | EL: `${pageContext.request.contextPath}`, `${pageContext.exception.message}` (em EL, `exception` não é objecto implícito) |
| `Class.forName("com.mysql.jdbc.Driver")` | classe antiga do driver | `com.mysql.cj.jdbc.Driver` |
| `@WebServlet("/")` | passaria a apanhar também a página inicial do portal | mapear só os 6 caminhos das acções |
| password `rootpasswordgiven` no código | credenciais nunca vão para o Git | ler da variável de ambiente, com o valor do professor como omissão |

## Dúvidas para confirmar

- [ ] **Enunciado literal** e **prazo**: colar o texto exacto do professor.
- [ ] **Porta 8080:** está ocupada pelo Tomcat 8.5 do XAMPP, que não corre código `jakarta.*`.
- [ ] **Modelo de dados:** páginas com o `User` do professor (`name`, `email`, `country`) ou adaptadas ao `UserDTO` (`nome`, `numeroEstudante`, `papel`)?
- [ ] **Base de dados:** palavra-passe do MySQL local e permissão para criar a BD `userdb`.
- [ ] **Duas páginas ou uma?** O modelo do professor separa lista e formulário.
- [ ] **Ficha T02:** a tarefa do DAO não tem ficha; criar retroactivamente?

## Plano (proposto — só depois de confirmado)

1. Issue-mãe `tarefa-professor` + issues por requisito; milestone; branch a partir de `develop`.
2. Modelo e DAO do professor (R5) + script SQL `userdb`.
3. Controller com as 6 acções (R4).
4. `user-list.jsp`, `user-form.jsp`, `Error.jsp` (R1–R3), adaptados como na tabela acima.
5. Compilar, correr no Tomcat 10, testar no navegador o ciclo completo: listar → novo → editar → apagar (R6).
6. `polimento-codigo` e `polimento-interface`; commits por requisito; PR para `develop` (R7).

## Critérios de aceitação (como provo que está feito)

- [ ] T03-R1: abrir `/list` e ver a tabela com os utilizadores da BD.
- [ ] T03-R2: em `/new` gravar um utilizador e vê-lo na lista; em `/edit?id=N` alterar e ver a mudança.
- [ ] T03-R3: provocar um erro (ex.: `/edit?id=abc`) e ver a página de erro com a mensagem.
- [ ] T03-R4: `/delete?id=N` remove o registo e volta à lista.
- [ ] T03-R5: `mvn clean package` sem erros; dados persistem depois de reiniciar o Tomcat.
- [ ] T03-R6: tudo acima verificado no navegador, em Tomcat 10.
- [ ] T03-R7: PR aberto para `develop` com a ficha completa.

## Notas para a defesa

- O que fiz e porquê: *(preencher no fim)*
- Onde está no código: *(preencher no fim)*
- Limitações conhecidas: *(preencher no fim)* — a apagar por GET e sem token CSRF é o modelo do professor, não é seguro para produção.

## Modo simulado (sem MySQL)

Como a BD local não estava acessível, o `UserServlet` usa por omissão o `UserDAOSimulado` (mesmos métodos
do `UserDAO`, dados em memória) e a lista mostra um aviso "Modo simulado". Para usar o MySQL: criar a BD
com `docs/sql/T03-userdb.sql` e arrancar o Tomcat com `SOS_DAO=mysql` e `SOS_DB_PASSWORD`.
O caminho MySQL **ainda não foi testado**.

## Registo

| Data | O que foi feito |
|---|---|
| 2026-11-23 | Auditoria do `Projecto_Servlet_JSP.txt`, ficha criada, requisitos extraídos |
| 2026-11-26 | Modo simulado: lista, novo, editar, apagar e erro testados em Tomcat 10 (porta 8082) |
