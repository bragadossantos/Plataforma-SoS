<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="Portal" />
    <jsp:param name="activo" value="portal" />
</jsp:include>

<div class="cabeca-pagina">
    <div>
        <h1>Sistemas da turma</h1>
        <p class="subtitulo">Sistemas web da turma de Programação IV (2026/27), alojados e monitorizados pela plataforma.
            <c:out value="${sistemas.size()}" /> publicados, <c:out value="${totalNoAr}" /> no ar.</p>
    </div>
</div>

<form class="filtros" method="get" action="${base}/">
    <div class="campo">
        <label for="q">Pesquisar</label>
        <input id="q" name="q" type="search" maxlength="60" value="<c:out value='${q}' />" placeholder="Nome, descrição ou autor">
    </div>
    <div class="campo">
        <label for="categoria">Categoria</label>
        <select id="categoria" name="categoria">
            <option value="">Todas</option>
            <c:forEach var="c" items="${categorias}">
                <option value="<c:out value='${c}' />" <c:if test="${c == categoriaEscolhida}">selected</c:if>><c:out value="${c}" /></option>
            </c:forEach>
        </select>
    </div>
    <button type="submit" class="botao botao--secundario">Filtrar</button>
</form>

<c:choose>
    <c:when test="${empty sistemas}">
        <div class="vazio">
            <c:choose>
                <c:when test="${not empty q or not empty categoriaEscolhida}">
                    Nenhum sistema corresponde à pesquisa. <a href="${base}/">Ver todos</a>.
                </c:when>
                <c:otherwise>
                    Ainda não há sistemas publicados. Os autores podem <a href="${base}/registo">criar conta</a> e submeter o seu <code>.war</code>.
                </c:otherwise>
            </c:choose>
        </div>
    </c:when>
    <c:otherwise>
        <div class="tabela-rolavel">
            <table class="tabela">
                <thead>
                    <tr><th>Sistema</th><th>Categoria</th><th>Autores</th><th>Estado</th><th></th></tr>
                </thead>
                <tbody>
                    <c:forEach var="s" items="${sistemas}">
                        <tr>
                            <td>
                                <a href="${base}/sistemas/<c:out value='${s.slug}' />"><strong><c:out value="${s.nome}" /></strong></a>
                                <span class="resumo"><c:out value="${s.descricao}" /></span>
                            </td>
                            <td><c:out value="${s.categoria}" /></td>
                            <td><c:out value="${s.autores}" /></td>
                            <td><span class="etiqueta-estado ${s.classeEstado}"><c:out value="${s.estadoPublico}" /></span></td>
                            <td>
                                <c:if test="${s.estado == 'ACTIVA'}">
                                    <c:choose>
                                        <c:when test="${s.externo}"><a href="<c:out value='${s.urlExterna}' />" rel="noopener" target="_blank">Abrir</a></c:when>
                                        <c:otherwise><a href="${base}/<c:out value='${s.slug}' />/">Abrir</a></c:otherwise>
                                    </c:choose>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
