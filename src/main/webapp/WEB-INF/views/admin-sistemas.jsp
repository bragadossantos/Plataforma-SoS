<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="Sistemas" />
    <jsp:param name="activo" value="admin-sistemas" />
</jsp:include>

<div class="cabeca-pagina"><h1>Sistemas</h1></div>

<c:choose>
    <c:when test="${empty todos}"><div class="vazio">Ainda não há sistemas submetidos.</div></c:when>
    <c:otherwise>
        <div class="tabela-rolavel">
            <table class="tabela">
                <thead><tr><th>Sistema</th><th>Autor</th><th>Endereço</th><th>Estado</th><th>Última verificação</th></tr></thead>
                <tbody>
                    <c:forEach var="s" items="${todos}">
                        <tr>
                            <td><a href="${base}/admin/sistemas/${s.id}"><strong><c:out value="${s.nome}" /></strong></a></td>
                            <td><c:out value="${s.autorNome}" /></td>
                            <td><c:choose>
                                <c:when test="${s.externo}">externo</c:when>
                                <c:otherwise><code>/<c:out value="${s.slug}" />/</code></c:otherwise>
                            </c:choose></td>
                            <td><span class="etiqueta-estado ${s.classeEstado}"><c:out value="${s.estadoPublico}" /></span></td>
                            <td><c:out value="${s.verificadoEmTexto}" /></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
