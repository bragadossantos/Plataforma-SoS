<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="pt">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Painel · Plataforma SoS</title>
    <link rel="stylesheet" href="${base}/static/css/base.css">
</head>
<body>
    <header class="topo">
        <span class="topo__marca">Plataforma SoS</span>
        <div class="topo__utilizador">
            <span><c:out value="${utilizador.nome}" /> · <c:out value="${utilizador.papel}" /></span>
            <form method="post" action="${base}/logout">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                <button type="submit" class="botao botao--secundario">Sair</button>
            </form>
        </div>
    </header>

    <main class="conteudo">
        <h1>Olá, <c:out value="${utilizador.nome}" /></h1>

        <section class="painel-bloco" aria-labelledby="titulo-conta">
            <h2 id="titulo-conta">A tua conta</h2>
            <dl class="dados">
                <dt>Email</dt>
                <dd><c:out value="${utilizador.email}" /></dd>
                <dt>Nº de estudante</dt>
                <dd><c:out value="${utilizador.numeroEstudante}" /></dd>
                <dt>Papel</dt>
                <dd>
                    <c:choose>
                        <c:when test="${utilizador.papel == 'ADMIN'}">Administrador</c:when>
                        <c:otherwise>Autor</c:otherwise>
                    </c:choose>
                </dd>
                <dt>Estado</dt>
                <dd><span class="estado estado--activo">● Activa</span></dd>
            </dl>
        </section>

        <section class="painel-bloco" aria-labelledby="titulo-sistemas">
            <h2 id="titulo-sistemas">Sistemas</h2>
            <p>
                Ainda não há sistemas registados na plataforma. A submissão de ficheiros
                <code>.war</code> e a listagem dos sistemas da turma são a fase seguinte.
            </p>
        </section>
    </main>
</body>
</html>
