<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="${sistema.nome}" />
    <jsp:param name="activo" value="meus" />
</jsp:include>

<p class="migalhas"><a href="${base}/autor/sistemas">Os meus sistemas</a> › <c:out value="${sistema.nome}" /></p>

<div class="cabeca-pagina">
    <h1><c:out value="${sistema.nome}" /></h1>
    <div class="acoes">
        <span class="etiqueta-estado ${sistema.classeEstado}"><c:out value="${sistema.estadoPublico}" /></span>
        <c:if test="${sistema.estado != 'REMOVIDA'}">
            <a class="botao botao--secundario botao--pequeno" href="${base}/autor/sistemas/${sistema.id}/editar">Editar dados</a>
        </c:if>
    </div>
</div>

<c:if test="${not empty sistema.motivo}">
    <p class="aviso aviso--aviso"><c:out value="${sistema.motivo}" /></p>
</c:if>

<section class="bloco" aria-labelledby="t-progresso">
    <h2 id="t-progresso">Progresso do processo</h2>
    <jsp:include page="/WEB-INF/views/partials/progresso.jsp" />
</section>

<section class="bloco" aria-labelledby="t-dados">
    <h2 id="t-dados">Dados</h2>
    <dl class="dados">
        <dt>Endereço</dt>
        <dd><c:choose>
            <c:when test="${sistema.externo}"><c:out value="${sistema.urlExterna}" /></c:when>
            <c:otherwise><code>/<c:out value="${sistema.slug}" />/</code></c:otherwise>
        </c:choose></dd>
        <dt>Categoria</dt><dd><c:out value="${sistema.categoria}" /></dd>
        <dt>Autores</dt><dd><c:out value="${sistema.autores}" /></dd>
        <dt>Última verificação</dt><dd><c:out value="${sistema.verificadoEmTexto}" /></dd>
    </dl>
    <c:if test="${sistema.publico}">
        <p><a href="${base}/sistemas/<c:out value='${sistema.slug}' />">Ver a página pública</a></p>
    </c:if>
</section>

<section class="bloco" aria-labelledby="t-versoes">
    <h2 id="t-versoes">Versões</h2>
    <c:choose>
        <c:when test="${empty versoes}"><p class="meta">Este sistema não tem versões (é um sistema externo).</p></c:when>
        <c:otherwise>
            <c:forEach var="v" items="${versoes}" varStatus="estado">
                <details <c:if test="${estado.first}">open</c:if>>
                    <summary>
                        Versão <c:out value="${v.numero}" /> ·
                        <span class="etiqueta-estado ${v.classeEstado}"><c:out value="${v.estadoTexto}" /></span>
                        <span class="meta"> <c:out value="${v.criadoEmTexto}" /> · <c:out value="${v.tamanhoTexto}" /></span>
                    </summary>
                    <c:if test="${not empty v.notas}"><p>Notas: <c:out value="${v.notas}" /></p></c:if>
                    <c:set var="versao" value="${v}" scope="request" />
                    <jsp:include page="/WEB-INF/views/partials/relatorio.jsp" />
                </details>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</section>

<section class="bloco" aria-labelledby="t-historico">
    <h2 id="t-historico">Histórico</h2>
    <jsp:include page="/WEB-INF/views/partials/historico.jsp" />
</section>

<c:if test="${not sistema.externo and sistema.estado != 'REMOVIDA'}">
    <section class="bloco formulario" aria-labelledby="t-nova">
        <h2 id="t-nova">Submeter nova versão</h2>
        <form method="post" action="${base}/autor/submeter" enctype="multipart/form-data">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
            <input type="hidden" name="sistema" value="${sistema.id}">
            <div class="campo">
                <label for="war">Ficheiro .war</label>
                <input id="war" name="war" type="file" accept=".war" required>
            </div>
            <div class="campo">
                <label for="sql">Script .sql (opcional)</label>
                <input id="sql" name="sql" type="file" accept=".sql">
            </div>
            <div class="campo">
                <label for="notas">O que mudou (opcional)</label>
                <input id="notas" name="notas" type="text" maxlength="500">
            </div>
            <button type="submit" class="botao botao--primario botao--auto">Submeter versão</button>
        </form>
    </section>
</c:if>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
