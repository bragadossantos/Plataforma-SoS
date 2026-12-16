# Tarefas do professor

Uma ficha por tarefa, criada a partir de [`_MODELO.md`](_MODELO.md). Nome: `TNN-<slug>.md` (ex.: `T01-prototipo-portal.md`).

## Índice

| Tarefa | Título | Prazo | Estado | Tag |
|---|---|---|---|---|
| [T01](T01-avaliacao1-ambiente-userdto.md) | Avaliação 1: Ambiente (IDE, Tomcat) e UserDTO | Próxima aula | Feita | `v1.0.0` |
| [T03](T03-avaliacao3-paginas-jsp.md) | Avaliação 3: Modelo de páginas JSP funcional | *entregue* | Feita | `v1.0.0` |
| [T04](T04-avaliacao4-login.md) | Avaliação 4: Ecrã de login da plataforma | 2026-11-26 | Feita | `v1.0.0` |
| [T05](T05-plataforma-completa.md) | Entrega final: plataforma completa | 2026-12-14 | Feita | `v1.0.0` |
| [T06](T06-modulos-transversais.md) | Módulos transversais do professor (prova de Janeiro de 2027) | Janeiro de 2027 | Feita | `v1.0.0` |

## Matriz de rastreabilidade

Liga cada requisito pedido pelo professor ao requisito do sistema (`docs/REQUISITOS.md`) e ao código.

| Requisito da tarefa | Requisito do sistema | Código | Teste / prova |
|---|---|---|---|
| T01-R1 (IDE + JDK) | RNF01 | `pom.xml` | Abrir no IntelliJ / VS Code |
| T01-R2 (Tomcat 10) | RNF01 | `C:\dev\tomcat10` | `startup.bat` e localhost:8080 |
| T01-R3 (Maven Base) | RNF01 | `pom.xml` | `mvn clean package` |
| T01-R4 (UserDTO) | RF01, RF02 | `ao.sos.hub.model.UserDTO` | Compilação e getters/setters |
| T03-R1 (lista) | — (modelo do professor) | `WEB-INF/views/user-list.jsp` | `/list` no navegador |
| T03-R2 (formulário) | — (modelo do professor) | `WEB-INF/views/user-form.jsp` | `/new` e `/edit?id=N` |
| T03-R3 (erro) | — (modelo do professor) | `WEB-INF/views/Error.jsp`, `WEB-INF/web.xml` | `/edit?id=abc` |
| T03-R4 (controller) | — (modelo do professor) | `com.xadmin.usermanagement.web.UserServlet` | 6 acções no navegador |
| T03-R5 (persistência) | — (modelo do professor) | `com.xadmin.usermanagement.{model,dao}`, `docs/sql/T03-userdb.sql` | dados persistem no MySQL |
| T04-R1 (ecrã de login) | RF02 | `WEB-INF/views/login.jsp` | `/login` no navegador |
| T04-R2 (autenticação) | RF02, RNF03 | `LoginServlet`, `AutenticacaoService`, `PasswordHasher`, `Csrf` | password certa entra, errada não |
| T04-R3 (painel, logout, filtro) | RF02, RF04 | `PainelServlet`, `LogoutServlet`, `AuthFilter` | `/painel` sem login volta ao `/login` |
| T04-R4 (execução no Tomcat) | RNF01 | `target/ROOT.war` | `http://localhost:8081/login` |
| T04-R5 (UserDTO/UserDAO) | RF02 | `UserDTO.semSenha()`, `UserDAO.procurarPorIdentificador` | pendente da BD |
| T06-R3 a R6 (acessos, utilizadores, perfis, permissões) | RF03, RF04, RF05 | `AuthFilter`, `AdminContasServlet`, `AdminPerfisServlet`, `PerfilService` | `/admin/perfis`, `/admin/contas` |
| T06-R7 a R10 (registo, consulta, actualização e progresso dos processos) | RF20, RF24, RF33 | `AutorSistemasServlet`, `SistemaDAO.pesquisar`, `EventoDAO`, `partials/progresso.jsp` | detalhe do sistema |
