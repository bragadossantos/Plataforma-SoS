# 🌐 Plataforma SoS — Sistema de Sistemas (Programação IV)

> **Plataforma web centralizada em Java 21 e Apache Tomcat 10 concebida para albergar, validar, implantar e monitorizar os sistemas web independentes desenvolvidos pelos colegas da turma.**

---

## 📌 Sobre o Projecto

No âmbito da cadeira de **Programação IV**, este projecto implementa na prática o conceito de **Sistema de Sistemas (SoS)**. Em vez de operar como uma aplicação isolada, a plataforma funciona como um ecossistema integrador e hospedeiro:

* 📦 **Recepção e Validação:** Os colegas submetem as suas aplicações em formato `.war`. A plataforma analisa o ficheiro e valida a conformidade técnica (bytecode Java ≤ 21, pacotes `jakarta.*`, integridade estrutural e o manifesto de configuração `sos.properties`).
* 🚀 **Deploy Automatizado:** Através da API do Tomcat Manager (`/manager/text`), a plataforma efetua a implantação, arranque e paragem dinâmica dos sistemas sem necessidade de reiniciar o servidor Tomcat.
* 📊 **Catálogo e Monitorização:** Portal público unificado com a lista de sistemas disponíveis (`http://<servidor>/<slug>/`), detalhe de autores, credenciais de demonstração e *health checks* periódicos para verificar se estão activos.
* 🗄️ **Isolamento de Dados:** Suporte a bases de dados MySQL 8 dedicadas por subsistema (`sos_<slug>`).

---

## 🛠️ Stack Tecnológica

| Componente | Tecnologia | Nota |
|---|---|---|
| **Linguagem** | Java 21 (LTS) | Compilação com `--release 17/21` |
| **Camada Web** | Jakarta Servlet 6.0 + JSP 3.1 + JSTL 3.0 | Padrão MVC (sem scriptlets nas views) |
| **Servidor Web** | Apache Tomcat 10.1.x | Plataforma implantada no contexto raiz (`ROOT`) |
| **Base de Dados** | MySQL 8 | Pool de conexões via `DataSource` JNDI |
| **Build & Gestão** | Apache Maven | Empacotamento em `ROOT.war` |
| **Deploy & Infra** | API Tomcat Manager + VM Ubuntu Server | VMware Workstation / VirtualBox |
| **Versionamento** | Git + GitHub | Conventional Commits e fluxo por branches |

---

## 📖 Documentação do Projecto

A documentação detalhada encontra-se na pasta [`docs/`](docs/):

* 📋 [**Requisitos e Arquitectura**](docs/REQUISITOS.md) — Requisitos funcionais, diagrama de estados, modelo de dados e fundamentação teórica de SoS.
* 🤝 [**Guia de Integração para os Colegas**](docs/GUIA-INTEGRACAO-COLEGAS.md) — Contrato técnico que os `.war` dos colegas devem cumprir para serem aceites pela plataforma.
* ⚙️ [**Instalação, Tomcat e Deploy**](docs/INSTALACAO-E-DEPLOY.md) — Comandos para configurar o ambiente no Windows (PowerShell) e na VM Ubuntu (bash/systemd/Nginx).
* 🔀 [**Fluxo de Versionamento Git**](docs/GIT-WORKFLOW.md) — Estrutura de branches (`main`, `develop`, `feature/*`), formato de commits e criação de tags de entrega.
* 🗺️ [**Roadmap e Ideias**](docs/ROADMAP.md) — Fases de evolução e ideias para valorizar a apresentação do tema.
* 📝 [**Tarefas e Entregas**](docs/tarefas/README.md) — Fichas individuais das tarefas atribuídas pelo professor e matriz de rastreabilidade.

---

## 🚀 Como Executar Localmente

### Pré-requisitos
* JDK 17 ou superior (o projecto compila com `--release 17`) e Apache Maven
* Apache Tomcat 10.1.x (por omissão em `C:\dev\tomcat10`, ou define `CATALINA_HOME`)
* MySQL Server 8 instalado (só os ficheiros; **não precisas da palavra-passe do teu MySQL**)

### Arranque em 1 comando (Windows, PowerShell)

```powershell
.\scripts\sos.ps1 tudo
```

Na primeira vez o script cria, em `%USERPROFILE%\.sos\` (fora do Git):
* um **MySQL próprio** do projecto na porta **3317** (não toca no teu serviço MySQL nem no do XAMPP; o script recusa-se a mexer num MySQL que não seja o dele), com a base `sos` e o utilizador `sos_app`;
* um **Tomcat próprio** na porta **8081** (a 8080 pode estar ocupada, ex.: XAMPP) com o *Tomcat Manager* activo para a plataforma;
* o ficheiro `sos.properties` com todas as ligações e passwords geradas.

Depois compila (`mvn clean package`), implanta o `ROOT.war` e abre em **http://localhost:8081/**.
Na primeira execução a aplicação cria as tabelas e as contas de demonstração (`Esquema.java`).

| Comando | O que faz |
|---|---|
| `.\scripts\sos.ps1 tudo` | BD + compilar + Tomcat + deploy (pode repetir-se sempre) |
| `.\scripts\sos.ps1 estado` | mostra o que está a correr |
| `.\scripts\sos.ps1 parar` | pára o Tomcat e a BD próprios |
| `.\scripts\sos.ps1 tudo -Porta 8080` | usa outra porta para o Tomcat |

### Testar tudo (sistemas de colegas incluídos)

```powershell
.\scripts\criar-war-exemplo.ps1        # gera target\exemplos\demo-colega.war e colega-javax.war
```
```bash
# Git Bash: ADMIN_PASS = password do administrador (2024001)
ADMIN_PASS='...' TESTAR_BD=1 ./scripts/testar-plataforma.sh
```
O teste percorre o ciclo real: registo, aprovação, submissão do `.war`, validação, deploy no Tomcat,
monitorização, parar/iniciar/remover e auditoria (90 verificações).

### Módulos transversais exigidos pelo professor (prova de Janeiro de 2027)

| Módulo | Onde está na plataforma |
|---|---|
| **Autenticação e segurança**: registo, login e controlo de acessos | `/registo`, `/login`, `/logout`; palavras-passe com PBKDF2, token CSRF, sessão segura, bloqueio por tentativas; `AuthFilter` exige uma permissão por área |
| **Administração**: utilizadores, perfis e permissões | `/admin/contas` (criar, pesquisar, editar, perfil, activar, bloquear, eliminar, repor password), `/admin/perfis` (perfis e matriz de permissões) |
| **Gestão operacional**: registo, consulta, actualização e progresso dos processos | `/autor/submeter` (registo), listas com pesquisa e filtros (consulta), `/autor/sistemas/<id>/editar` e novas versões (actualização), barra de progresso por etapas e histórico de eventos (acompanhamento) |

Ver a ficha [T06](docs/tarefas/T06-modulos-transversais.md).

### O que a plataforma faz

| Quem | Onde | O quê |
|---|---|---|
| Visitante | `/` e `/sistemas/<slug>` | vê os sistemas, o estado (No ar, Lento, Em baixo, Parado) e abre-os em `/<slug>/` |
| Autor | `/registo`, `/autor/submeter`, `/autor/sistemas` | cria conta (fica pendente), submete `.war` + `.sql`, vê o relatório de validação, envia novas versões |
| Administrador | `/admin/contas`, `/admin/perfis`, `/admin/sistemas`, `/admin/auditoria` | gere utilizadores, perfis e permissões, aprova versões, implanta, pára, inicia, recarrega, remove, cria a base `sos_<slug>` do colega |

As contas de demonstração (criadas só numa BD vazia) são `adriano.tchiloya@isptec.co.ao` (administrador),
`biblioteca.autor@isptec.co.ao` (autor) e `farmacia.autor@isptec.co.ao` (autor, pendente). As passwords
não estão no repositório (só o hash); foram entregues ao autor.

### Configuração (produção ou outra máquina)

Ordem de prioridade: variável de ambiente `SOS_<CHAVE>` (ex.: `db.url` → `SOS_DB_URL`) → ficheiro
indicado em `SOS_CONFIG` → `~/.sos/sos.properties`. Na VM, a BD também pode vir do `DataSource` JNDI
`java:comp/env/jdbc/sos` (ver [INSTALACAO-E-DEPLOY.md](docs/INSTALACAO-E-DEPLOY.md)).

| Chave | Para quê |
|---|---|
| `db.url`, `db.user`, `db.password` | base `sos` da plataforma |
| `db.admin.url`, `db.admin.user`, `db.admin.password` | criar a base `sos_<slug>` de cada colega (opcional) |
| `uploads.dir` | onde se guardam os `.war` enviados (fora do `ROOT.war`) |
| `tomcat.url`, `tomcat.manager.user`, `tomcat.manager.password` | Tomcat Manager (papel `manager-script`) e health checks |
| `monitor.intervalo` | segundos entre verificações de saúde (por omissão 60) |
| `registo.dominio` | se definido, só aceita emails desse domínio (ex.: `isptec.co.ao`) |

### Telas das avaliações anteriores
* `/users`: demonstração do `UserDTO` (T01). `/list`, `/new`: telas JSP do professor (T03), em modo simulado sem MySQL.
* `/login`: ecrã de login (T04), agora ligado à base de dados.

---

## 👨‍💻 Autor

* **Braga Dos Santos**
* Cadeira: Programação IV (Ano Lectivo 2026/27)
* Repositório: [plataforma-sos](https://github.com/bragadossantos/plataforma-sos)

