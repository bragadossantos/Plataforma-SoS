# Tarefas do professor

Uma ficha por tarefa, criada a partir de [`_MODELO.md`](_MODELO.md). Nome: `TNN-<slug>.md` (ex.: `T01-prototipo-portal.md`).

## Índice

| Tarefa | Título | Prazo | Estado | Tag |
|---|---|---|---|---|
| [T01](T01-avaliacao1-ambiente-userdto.md) | Avaliação 1: Ambiente (IDE, Tomcat) e UserDTO | Próxima aula | Em curso | `v0.1.0` |
| [T04](T04-avaliacao4-login.md) | Avaliação 4: Ecrã de login da plataforma | 2026-11-26 | Em curso | — |

## Matriz de rastreabilidade

Liga cada requisito pedido pelo professor ao requisito do sistema (`docs/REQUISITOS.md`) e ao código.

| Requisito da tarefa | Requisito do sistema | Código | Teste / prova |
|---|---|---|---|
| T01-R1 (IDE + JDK) | RNF01 | `pom.xml` | Abrir no IntelliJ / VS Code |
| T01-R2 (Tomcat 10) | RNF01 | `C:\dev\tomcat10` | `startup.bat` e localhost:8080 |
| T01-R3 (Maven Base) | RNF01 | `pom.xml` | `mvn clean package` |
| T01-R4 (UserDTO) | RF01, RF02 | `ao.sos.hub.model.UserDTO` | Compilação e getters/setters |
| T04-R1 (ecrã de login) | RF02 | `WEB-INF/views/login.jsp` | `/login` no navegador |
| T04-R2 (autenticação) | RF02, RNF03 | `LoginServlet`, `AutenticacaoService`, `PasswordHasher`, `Csrf` | password certa entra, errada não |
| T04-R3 (painel, logout, filtro) | RF02, RF04 | `PainelServlet`, `LogoutServlet`, `AuthFilter` | `/painel` sem login volta ao `/login` |
| T04-R4 (execução no Tomcat) | RNF01 | `target/ROOT.war` | `http://localhost:8081/login` |
| T04-R5 (UserDTO/UserDAO) | RF02 | `UserDTO.semSenha()`, `UserDAO.procurarPorIdentificador`, `docs/sql/T04-sos.sql` | pendente da BD |

