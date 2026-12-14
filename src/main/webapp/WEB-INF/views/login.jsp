<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="pt">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Entrar · Plataforma SoS</title>
    <link rel="icon" href="${base}/static/favicon.svg" type="image/svg+xml">
    <link rel="stylesheet" href="${base}/static/css/base.css?v=${applicationScope.versaoRecursos}">
</head>
<body>
    <main class="login">
        <section class="login__apresentacao" aria-labelledby="titulo-plataforma">
            <span class="etiqueta">Programação IV · 2026/27</span>
            <h1 id="titulo-plataforma">Plataforma SoS</h1>
            <p class="lead">
                Sistema de Sistemas: aloja, implanta, lista e monitoriza os sistemas web
                desenvolvidos pelos colegas da turma, num portal único.
            </p>

            <h2>Como funciona</h2>
            <ol class="passos">
                <li><strong>Entrega</strong>Cada autor submete o seu sistema como ficheiro <code>.war</code>.</li>
                <li><strong>Validação</strong>A plataforma verifica o ficheiro antes de o publicar.</li>
                <li><strong>Implantação</strong>O sistema é implantado no Apache Tomcat e fica disponível em <code>/&lt;slug&gt;</code>.</li>
                <li><strong>Monitorização</strong>O estado de cada sistema (no ar, parado ou com falha) é verificado e mostrado no portal.</li>
            </ol>

            <h2>Quem entra</h2>
            <dl class="papeis">
                <dt>Administrador</dt>
                <dd>Aprova contas, implanta, pára e remove sistemas e acompanha a monitorização.</dd>
                <dt>Autor</dt>
                <dd>Colega da turma que entrega o seu sistema e acompanha o estado do que submeteu.</dd>
            </dl>
        </section>

        <section class="login__acesso" aria-labelledby="titulo-entrar">
            <div class="cartao">
                <h2 id="titulo-entrar">Entrar</h2>

                <c:if test="${not empty param.saiu}">
                    <p class="aviso aviso--ok" role="status">Sessão terminada.</p>
                </c:if>
                <c:if test="${not empty flashTexto}">
                    <p class="aviso aviso--${flashTipo}" role="status"><c:out value="${flashTexto}" /></p>
                </c:if>
                <c:if test="${not empty erro}">
                    <p class="aviso aviso--erro" role="alert"><c:out value="${erro}" /></p>
                </c:if>

                <form method="post" action="${base}/login">
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">

                    <div class="campo">
                        <label for="identificador">Email institucional ou nº de estudante</label>
                        <input id="identificador" name="identificador" type="text" required autofocus
                               maxlength="100" autocomplete="username" autocapitalize="none" spellcheck="false"
                               value="<c:out value='${identificador}' />">
                        <small>Ex.: adriano.tchiloya@isptec.co.ao ou 2024001</small>
                    </div>

                    <div class="campo">
                        <label for="password">Palavra-passe</label>
                        <div class="campo__password">
                            <input id="password" name="password" type="password" required
                                   maxlength="128" autocomplete="current-password">
                            <button type="button" class="botao-texto" id="mostrar"
                                    aria-controls="password" aria-pressed="false">Mostrar</button>
                        </div>
                    </div>

                    <button type="submit" class="botao botao--primario">Entrar</button>
                </form>

                <p class="ajuda">
                    Ainda não tens conta? <a href="${base}/registo">Criar conta de autor</a>
                    (fica pendente até o administrador a aprovar).
                </p>
                <p class="ajuda"><a href="${base}/">Ver os sistemas da turma</a> sem iniciar sessão.</p>
                <p class="rodape">Plataforma SoS · Programação IV · 2026/27</p>
            </div>
        </section>
    </main>
    <script src="${base}/static/js/login.js?v=${applicationScope.versaoRecursos}"></script>
</body>
</html>
