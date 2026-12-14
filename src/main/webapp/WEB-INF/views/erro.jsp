<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="codigo" value="${requestScope['jakarta.servlet.error.status_code']}" />
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="Erro" />
</jsp:include>

<div class="formulario">
    <c:choose>
        <c:when test="${codigo == 404}">
            <h1>Página não encontrada</h1>
            <p>O endereço que abriste não existe nesta plataforma.</p>
        </c:when>
        <c:when test="${codigo == 403}">
            <h1>Sem permissão</h1>
            <p><c:out value="${empty requestScope['jakarta.servlet.error.message'] ? 'Não tens permissão para ver esta página.' : requestScope['jakarta.servlet.error.message']}" /></p>
        </c:when>
        <c:otherwise>
            <h1>Algo correu mal</h1>
            <p>
                <c:choose>
                    <c:when test="${not empty pageContext.exception and pageContext.exception['class'].simpleName == 'ErroPlataforma'}"><c:out value="${pageContext.exception.message}" /></c:when>
                    <c:otherwise>Ocorreu um erro inesperado. Tenta outra vez; se continuar, avisa o administrador.</c:otherwise>
                </c:choose>
            </p>
        </c:otherwise>
    </c:choose>
    <p><a href="${base}/">Voltar ao portal</a></p>
</div>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
