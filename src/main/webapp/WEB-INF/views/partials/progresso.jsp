<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Progresso do processo do sistema que estiver em ${sistema}: barra, percentagem e as quatro etapas. --%>
<div class="progresso">
    <div class="barra <c:if test="${sistema.progressoComProblema}">barra--erro</c:if>" role="progressbar"
         aria-label="Progresso do processo" aria-valuenow="${sistema.progresso}" aria-valuemin="0" aria-valuemax="100">
        <span style="width: ${sistema.progresso}%"></span>
    </div>
    <p class="meta"><strong><c:out value="${sistema.progresso}" />%</strong> do processo concluído</p>
    <ol class="etapas">
        <c:forEach var="e" items="${sistema.etapas}">
            <li class="etapa etapa--${e.situacao}">
                <span class="etapa__simbolo" aria-hidden="true"><c:out value="${e.simbolo}" /></span>
                <span><strong><c:out value="${e.nome}" /></strong>
                    <c:if test="${not empty e.detalhe}"><span class="meta"> — <c:out value="${e.detalhe}" /></span></c:if></span>
            </li>
        </c:forEach>
    </ol>
</div>
