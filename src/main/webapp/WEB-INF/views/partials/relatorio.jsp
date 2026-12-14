<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Relatório de validação (V1 a V8) da versão que estiver em ${versao}. --%>
<c:choose>
    <c:when test="${empty versao.relatorio}">
        <p class="meta">Sem relatório de validação.</p>
    </c:when>
    <c:otherwise>
        <ul class="relatorio">
            <c:forEach var="item" items="${versao.relatorio}">
                <li>
                    <span class="etiqueta-estado ${item.classe}"><c:out value="${item.textoNivel}" /></span>
                    <span class="codigo"><c:out value="${item.codigo}" /></span>
                    <strong><c:out value="${item.titulo}" /></strong>
                    <span><c:out value="${item.detalhe}" /></span>
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>
