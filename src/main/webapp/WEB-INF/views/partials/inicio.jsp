<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}" scope="request" />
<!DOCTYPE html>
<html lang="pt">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${param.titulo}" /> · Plataforma SoS</title>
    <link rel="icon" href="${base}/static/favicon.svg" type="image/svg+xml">
    <link rel="stylesheet" href="${base}/static/css/base.css?v=${applicationScope.versaoRecursos}">
    <link rel="stylesheet" href="${base}/static/css/plataforma.css?v=${applicationScope.versaoRecursos}">
</head>
<body>
<header class="cabecalho">
    <div class="cabecalho__interior">
        <a class="marca" href="${base}/">Plataforma SoS</a>
        <nav class="nav" aria-label="Principal">
            <a href="${base}/" <c:if test="${param.activo == 'portal'}">aria-current="page"</c:if>>Portal</a>
            <c:if test="${not empty sessionScope.utilizador}">
                <a href="${base}/painel" <c:if test="${param.activo == 'painel'}">aria-current="page"</c:if>>Painel</a>
                <c:if test="${sessionScope.permissoes.contains('SISTEMAS_SUBMETER')}">
                    <a href="${base}/autor/sistemas" <c:if test="${param.activo == 'meus'}">aria-current="page"</c:if>>Os meus sistemas</a>
                    <a href="${base}/autor/submeter" <c:if test="${param.activo == 'submeter'}">aria-current="page"</c:if>>Submeter</a>
                </c:if>
                <c:if test="${sessionScope.permissoes.contains('SISTEMAS_GERIR')}">
                    <a href="${base}/admin/sistemas" <c:if test="${param.activo == 'admin-sistemas'}">aria-current="page"</c:if>>Sistemas</a>
                </c:if>
                <c:if test="${sessionScope.permissoes.contains('CONTAS_GERIR')}">
                    <a href="${base}/admin/contas" <c:if test="${param.activo == 'admin-contas'}">aria-current="page"</c:if>>Utilizadores</a>
                </c:if>
                <c:if test="${sessionScope.permissoes.contains('PERFIS_GERIR')}">
                    <a href="${base}/admin/perfis" <c:if test="${param.activo == 'admin-perfis'}">aria-current="page"</c:if>>Perfis</a>
                </c:if>
                <c:if test="${sessionScope.permissoes.contains('AUDITORIA_VER')}">
                    <a href="${base}/admin/auditoria" <c:if test="${param.activo == 'admin-auditoria'}">aria-current="page"</c:if>>Auditoria</a>
                </c:if>
            </c:if>
        </nav>
        <div class="sessao">
            <c:choose>
                <c:when test="${not empty sessionScope.utilizador}">
                    <span><c:out value="${sessionScope.utilizador.nome}" /> · <c:out value="${sessionScope.utilizador.papel}" /></span>
                    <form method="post" action="${base}/logout">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                        <button type="submit" class="botao botao--secundario botao--pequeno">Sair</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <a href="${base}/login">Entrar</a>
                    <a href="${base}/registo">Criar conta</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>
<main class="pagina">
    <c:if test="${not empty applicationScope.arranqueErro}">
        <p class="aviso aviso--erro" role="alert">Arranque incompleto: <c:out value="${applicationScope.arranqueErro}" /></p>
    </c:if>
    <c:if test="${not empty flashTexto}">
        <p class="aviso aviso--${flashTipo}" role="status"><c:out value="${flashTexto}" /></p>
    </c:if>
