<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="${sistema.nome}" />
    <jsp:param name="activo" value="admin-sistemas" />
</jsp:include>
<c:set var="accaoUrl" value="${base}/admin/sistemas/${sistema.id}" />

<p class="migalhas"><a href="${base}/admin/sistemas">Sistemas</a> › <c:out value="${sistema.nome}" /></p>

<div class="cabeca-pagina">
    <h1><c:out value="${sistema.nome}" /></h1>
    <span class="etiqueta-estado ${sistema.classeEstado}"><c:out value="${sistema.estadoPublico}" /></span>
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
        <dt>Autor</dt><dd><c:out value="${sistema.autorNome}" /> (autores: <c:out value="${sistema.autores}" />)</dd>
        <dt>Endereço</dt>
        <dd><c:choose>
            <c:when test="${sistema.externo}"><c:out value="${sistema.urlExterna}" /></c:when>
            <c:otherwise><code>/<c:out value="${sistema.slug}" />/</code></c:otherwise>
        </c:choose></dd>
        <dt>Categoria</dt><dd><c:out value="${sistema.categoria}" /></dd>
        <dt>Descrição</dt><dd><c:out value="${sistema.descricao}" /></dd>
        <dt>Última verificação</dt>
        <dd><c:out value="${sistema.verificadoEmTexto}" /><c:if test="${not empty sistema.latenciaMs}"> · <c:out value="${sistema.latenciaMs}" /> ms</c:if></dd>
    </dl>

    <div class="acoes">
        <c:if test="${not sistema.externo and (sistema.estado == 'VALIDADA' or sistema.estado == 'ACTIVA' or sistema.estado == 'PARADA')}">
            <form method="post" action="${accaoUrl}" onsubmit="return confirm('Criar (ou repor a password de) a base de dados deste sistema?');">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                <input type="hidden" name="accao" value="criar-bd">
                <button class="botao botao--secundario botao--pequeno">Criar base de dados</button>
            </form>
        </c:if>
        <c:if test="${sistema.estado == 'VALIDADA' and sistema.externo}">
            <form method="post" action="${accaoUrl}">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                <input type="hidden" name="accao" value="aprovar-externo">
                <button class="botao botao--primario botao--pequeno botao--auto">Aprovar e publicar</button>
            </form>
        </c:if>
        <c:if test="${sistema.estado == 'ACTIVA'}">
            <form method="post" action="${accaoUrl}">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                <input type="hidden" name="accao" value="parar">
                <button class="botao botao--secundario botao--pequeno">Parar</button>
            </form>
            <c:if test="${not sistema.externo}">
                <form method="post" action="${accaoUrl}">
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                    <input type="hidden" name="accao" value="recarregar">
                    <button class="botao botao--secundario botao--pequeno">Recarregar</button>
                </form>
            </c:if>
        </c:if>
        <c:if test="${sistema.estado == 'PARADA'}">
            <form method="post" action="${accaoUrl}">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                <input type="hidden" name="accao" value="iniciar">
                <button class="botao botao--primario botao--pequeno botao--auto">Iniciar</button>
            </form>
        </c:if>
        <c:if test="${sistema.estado == 'ACTIVA' or sistema.estado == 'PARADA' or sistema.estado == 'FALHOU'}">
            <form method="post" action="${accaoUrl}" onsubmit="return confirm('Remover este sistema do Tomcat e do portal?');">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                <input type="hidden" name="accao" value="remover">
                <button class="botao botao--perigo botao--pequeno">Remover</button>
            </form>
        </c:if>
    </div>
</section>

<section class="bloco" aria-labelledby="t-versoes">
    <h2 id="t-versoes">Versões</h2>
    <c:choose>
        <c:when test="${empty versoes}"><p class="meta">Sem versões (sistema externo).</p></c:when>
        <c:otherwise>
            <c:forEach var="v" items="${versoes}" varStatus="estado">
                <details <c:if test="${estado.first or v.porAprovar}">open</c:if>>
                    <summary>
                        Versão <c:out value="${v.numero}" /> ·
                        <span class="etiqueta-estado ${v.classeEstado}"><c:out value="${v.estadoTexto}" /></span>
                        <span class="meta"> <c:out value="${v.criadoEmTexto}" /> · <c:out value="${v.tamanhoTexto}" /></span>
                    </summary>
                    <c:if test="${not empty v.notas}"><p>Notas: <c:out value="${v.notas}" /></p></c:if>
                    <c:if test="${not empty v.scriptSql}"><p class="meta">Tem script .sql anexo.</p></c:if>
                    <c:set var="versao" value="${v}" scope="request" />
                    <jsp:include page="/WEB-INF/views/partials/relatorio.jsp" />
                    <c:if test="${v.porAprovar}">
                        <div class="acoes">
                            <form method="post" action="${accaoUrl}">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                                <input type="hidden" name="accao" value="aprovar"><input type="hidden" name="versao" value="${v.id}">
                                <button class="botao botao--primario botao--pequeno botao--auto">Aprovar e implantar</button>
                            </form>
                            <form method="post" action="${accaoUrl}">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                                <input type="hidden" name="accao" value="rejeitar"><input type="hidden" name="versao" value="${v.id}">
                                <input type="text" name="motivo" maxlength="300" placeholder="Motivo da rejeição" aria-label="Motivo da rejeição">
                                <button class="botao botao--perigo botao--pequeno">Rejeitar</button>
                            </form>
                        </div>
                    </c:if>
                </details>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</section>

<section class="bloco" aria-labelledby="t-historico">
    <h2 id="t-historico">Histórico</h2>
    <jsp:include page="/WEB-INF/views/partials/historico.jsp" />
</section>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
