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

<c:choose>
    <c:when test="${empty meus}">
        <div class="vazio">Ainda não submeteste nenhum sistema. <a href="${base}/autor/submeter">Submeter o primeiro</a>.</div>
    </c:when>
    <c:otherwise>
        <div class="tabela-rolavel">
            <table class="tabela">
                <thead><tr><th>Sistema</th><th>Endereço</th><th>Estado</th><th>Criado em</th></tr></thead>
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
                            <td><c:out value="${s.criadoEmTexto}" /></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
