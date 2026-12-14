<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="Os meus sistemas" />
    <jsp:param name="activo" value="meus" />
</jsp:include>

<div class="cabeca-pagina">
    <h1>Os meus sistemas</h1>
    <a class="botao botao--primario botao--auto" href="${base}/autor/submeter">Submeter sistema</a>
</div>

<form class="linha-filtros" method="get" action="${base}/autor/sistemas">
    <div class="campo">
        <label for="q">Pesquisar</label>
        <input id="q" name="q" type="search" maxlength="60" value="<c:out value='${q}' />" placeholder="Nome, identificador ou autor">
    </div>
    <div class="campo">
        <label for="estado">Estado</label>
        <select id="estado" name="estado">
            <option value="">Todos</option>
            <option value="SUBMETIDA" <c:if test="${estadoEscolhido == 'SUBMETIDA'}">selected</c:if>>Submetido</option>
            <option value="VALIDADA" <c:if test="${estadoEscolhido == 'VALIDADA'}">selected</c:if>>Validado, à espera de aprovação</option>
            <option value="REJEITADA" <c:if test="${estadoEscolhido == 'REJEITADA'}">selected</c:if>>Rejeitado</option>
            <option value="ACTIVA" <c:if test="${estadoEscolhido == 'ACTIVA'}">selected</c:if>>Activo</option>
            <option value="PARADA" <c:if test="${estadoEscolhido == 'PARADA'}">selected</c:if>>Parado</option>
            <option value="FALHOU" <c:if test="${estadoEscolhido == 'FALHOU'}">selected</c:if>>Falhou o deploy</option>
            <option value="REMOVIDA" <c:if test="${estadoEscolhido == 'REMOVIDA'}">selected</c:if>>Removido</option>
        </select>
    </div>
    <button type="submit" class="botao botao--secundario">Filtrar</button>
</form>

<c:choose>
    <c:when test="${empty meus}">
        <div class="vazio">Nenhum sistema encontrado. <a href="${base}/autor/submeter">Submeter um sistema</a>.</div>
    </c:when>
    <c:otherwise>
        <div class="tabela-rolavel">
            <table class="tabela">
                <thead><tr><th>Sistema</th><th>Endereço</th><th>Estado</th><th>Progresso</th><th>Criado em</th></tr></thead>
                <tbody>
                    <c:forEach var="s" items="${meus}">
                        <tr>
                            <td>
                                <a href="${base}/autor/sistemas/${s.id}"><strong><c:out value="${s.nome}" /></strong></a>
                                <c:if test="${not empty s.motivo}"><span class="meta"><c:out value="${s.motivo}" /></span></c:if>
                            </td>
                            <td><c:choose>
                                <c:when test="${s.externo}">externo</c:when>
                                <c:otherwise><code>/<c:out value="${s.slug}" />/</code></c:otherwise>
                            </c:choose></td>
                            <td><span class="etiqueta-estado ${s.classeEstado}"><c:out value="${s.estadoPublico}" /></span></td>
                            <td>
                                <div class="barra barra--mini <c:if test="${s.progressoComProblema}">barra--erro</c:if>" role="progressbar" aria-label="Progresso" aria-valuenow="${s.progresso}" aria-valuemin="0" aria-valuemax="100"><span style="width: ${s.progresso}%"></span></div>
                                <span class="meta"><c:out value="${s.progresso}" />%</span>
                            </td>
                            <td><c:out value="${s.criadoEmTexto}" /></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
