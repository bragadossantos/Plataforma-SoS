<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="Painel" />
    <jsp:param name="activo" value="painel" />
</jsp:include>

<div class="cabeca-pagina">
    <h1>Olá, <c:out value="${utilizador.nome}" /></h1>
    <c:if test="${sessionScope.permissoes.contains('SISTEMAS_SUBMETER')}">
        <a class="botao botao--primario botao--auto" href="${base}/autor/submeter">Submeter sistema</a>
    </c:if>
</div>

<c:if test="${sessionScope.permissoes.contains('CONTAS_GERIR') or sessionScope.permissoes.contains('SISTEMAS_GERIR')}">
    <div class="estatisticas">
        <div class="estatistica"><strong><c:out value="${contasPendentes}" /></strong><span>contas por aprovar</span></div>
        <div class="estatistica"><strong><c:out value="${versoesPorAprovar}" /></strong><span>versões por aprovar</span></div>
        <div class="estatistica"><strong><c:out value="${sistemasActivos}" /></strong><span>sistemas activos</span></div>
        <div class="estatistica"><strong><c:out value="${sistemasNoAr}" /></strong><span>no ar</span></div>
        <div class="estatistica"><strong><c:out value="${sistemasEmBaixo}" /></strong><span>em baixo</span></div>
    </div>
    <p class="acoes">
        <c:if test="${sessionScope.permissoes.contains('CONTAS_GERIR')}"><a href="${base}/admin/contas">Gerir utilizadores</a> · </c:if>
        <c:if test="${sessionScope.permissoes.contains('PERFIS_GERIR')}"><a href="${base}/admin/perfis">Perfis e permissões</a> · </c:if>
        <c:if test="${sessionScope.permissoes.contains('SISTEMAS_GERIR')}"><a href="${base}/admin/sistemas">Gerir sistemas</a> · </c:if>
        <c:if test="${sessionScope.permissoes.contains('AUDITORIA_VER')}"><a href="${base}/admin/auditoria">Ver auditoria</a></c:if>
    </p>
</c:if>

<section class="bloco" aria-labelledby="t-conta">
    <h2 id="t-conta">A tua conta</h2>
    <dl class="dados">
        <dt>Email</dt><dd><c:out value="${utilizador.email}" /></dd>
        <dt>Nº de estudante</dt><dd><c:out value="${utilizador.numeroEstudante}" /></dd>
        <dt>Perfil</dt><dd><c:out value="${utilizador.papel}" /></dd>
        <dt>Estado</dt><dd><span class="etiqueta-estado etiqueta-estado--ok">Activa</span></dd>
    </dl>
</section>

<c:if test="${sessionScope.permissoes.contains('SISTEMAS_SUBMETER')}">
<section class="bloco" aria-labelledby="t-sistemas">
    <h2 id="t-sistemas">Os teus sistemas</h2>
    <c:choose>
        <c:when test="${empty meus}">
            <p>Ainda não submeteste nenhum sistema. <a href="${base}/autor/submeter">Submeter o primeiro</a>.</p>
        </c:when>
        <c:otherwise>
            <div class="tabela-rolavel">
                <table class="tabela">
                    <thead><tr><th>Sistema</th><th>Estado</th><th>Criado em</th></tr></thead>
                    <tbody>
                        <c:forEach var="s" items="${meus}">
                            <tr>
                                <td><a href="${base}/autor/sistemas/${s.id}"><c:out value="${s.nome}" /></a></td>
                                <td><span class="etiqueta-estado ${s.classeEstado}"><c:out value="${s.estadoPublico}" /></span></td>
                                <td><c:out value="${s.criadoEmTexto}" /></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>
</c:if>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
