<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="Auditoria" />
    <jsp:param name="activo" value="admin-auditoria" />
</jsp:include>

<div class="cabeca-pagina"><h1>Auditoria</h1></div>
<p class="subtitulo">As últimas 200 acções: quem fez o quê e quando.</p>

<c:choose>
    <c:when test="${empty registos}"><div class="vazio">Ainda não há registos.</div></c:when>
    <c:otherwise>
        <div class="tabela-rolavel">
            <table class="tabela">
                <thead><tr><th>Quando</th><th>Utilizador</th><th>Acção</th><th>Detalhe</th><th>IP</th></tr></thead>
                <tbody>
                    <c:forEach var="r" items="${registos}">
                        <tr>
                            <td><c:out value="${r.quandoTexto}" /></td>
                            <td><c:out value="${r.utilizador}" /></td>
                            <td><code><c:out value="${r.accao}" /></code></td>
                            <td><c:out value="${r.detalhe}" /></td>
                            <td><c:out value="${r.ip}" /></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
