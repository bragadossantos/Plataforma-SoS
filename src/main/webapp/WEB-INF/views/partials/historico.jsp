<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Histórico de eventos do processo (request attribute "eventos"). --%>
<c:choose>
    <c:when test="${empty eventos}"><p class="meta">Ainda não há eventos registados.</p></c:when>
    <c:otherwise>
        <div class="tabela-rolavel">
            <table class="tabela">
                <thead><tr><th>Quando</th><th>Evento</th><th>Detalhe</th><th>Quem</th></tr></thead>
                <tbody>
                    <c:forEach var="ev" items="${eventos}">
                        <tr>
                            <td><c:out value="${ev.quandoTexto}" /></td>
                            <td><strong><c:out value="${ev.evento}" /></strong></td>
                            <td><c:out value="${ev.detalhe}" /></td>
                            <td><c:out value="${ev.utilizador}" /></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>
