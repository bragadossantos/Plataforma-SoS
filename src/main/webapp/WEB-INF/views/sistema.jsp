<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="${sistema.nome}" />
    <jsp:param name="activo" value="portal" />
</jsp:include>

<p class="migalhas"><a href="${base}/">Portal</a> › <c:out value="${sistema.nome}" /></p>

<div class="cabeca-pagina">
    <h1><c:out value="${sistema.nome}" /></h1>
    <div class="acoes">
        <span class="etiqueta-estado ${sistema.classeEstado}"><c:out value="${sistema.estadoPublico}" /></span>
        <c:if test="${sistema.estado == 'ACTIVA'}">
            <c:choose>
                <c:when test="${sistema.externo}"><a class="botao botao--primario botao--auto" href="<c:out value='${sistema.urlExterna}' />" rel="noopener" target="_blank">Abrir sistema</a></c:when>
                <c:otherwise><a class="botao botao--primario botao--auto" href="${base}/<c:out value='${sistema.slug}' />/">Abrir sistema</a></c:otherwise>
            </c:choose>
        </c:if>
    </div>
</div>

<section class="bloco" aria-labelledby="t-sobre">
    <h2 id="t-sobre">Sobre</h2>
    <p><c:out value="${sistema.descricao}" /></p>
    <dl class="dados">
        <dt>Categoria</dt><dd><c:out value="${sistema.categoria}" /></dd>
        <dt>Autores</dt><dd><c:out value="${sistema.autores}" /></dd>
        <dt>Tipo</dt><dd><c:out value="${sistema.externo ? 'Alojado noutro servidor' : 'Alojado na plataforma'}" /></dd>
        <dt>Endereço</dt>
        <dd><c:choose>
            <c:when test="${sistema.externo}"><c:out value="${sistema.urlExterna}" /></c:when>
            <c:otherwise><code>/<c:out value="${sistema.slug}" />/</code></c:otherwise>
        </c:choose></dd>
        <dt>Última verificação</dt>
        <dd><c:out value="${sistema.verificadoEmTexto}" />
            <c:if test="${not empty sistema.latenciaMs}"> · <c:out value="${sistema.latenciaMs}" /> ms</c:if></dd>
        <c:if test="${not empty sistema.demoCredenciais}">
            <dt>Acesso de demonstração</dt><dd><c:out value="${sistema.demoCredenciais}" /></dd>
        </c:if>
    </dl>
</section>

<c:if test="${not empty versoes}">
    <section class="bloco" aria-labelledby="t-versoes">
        <h2 id="t-versoes">Versões</h2>
        <div class="tabela-rolavel">
            <table class="tabela">
                <thead><tr><th>Versão</th><th>Estado</th><th>Data</th><th>Notas</th></tr></thead>
                <tbody>
                    <c:forEach var="v" items="${versoes}">
                        <tr>
                            <td>v<c:out value="${v.numero}" /></td>
                            <td><span class="etiqueta-estado ${v.classeEstado}"><c:out value="${v.estadoTexto}" /></span></td>
                            <td><c:out value="${v.criadoEmTexto}" /></td>
                            <td><c:out value="${v.notas}" /></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </section>
</c:if>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
