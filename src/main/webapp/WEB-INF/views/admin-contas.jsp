<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="Utilizadores" />
    <jsp:param name="activo" value="admin-contas" />
</jsp:include>

<div class="cabeca-pagina">
    <h1>Utilizadores</h1>
    <a class="botao botao--primario botao--auto" href="${base}/admin/contas/novo">Criar utilizador</a>
</div>

<form class="linha-filtros" method="get" action="${base}/admin/contas">
    <div class="campo">
        <label for="q">Pesquisar</label>
        <input id="q" name="q" type="search" maxlength="60" value="<c:out value='${q}' />" placeholder="Nome, email ou nº de estudante">
    </div>
    <div class="campo">
        <label for="estado">Estado</label>
        <select id="estado" name="estado">
            <option value="">Todos</option>
            <option value="PENDENTE" <c:if test="${estadoEscolhido == 'PENDENTE'}">selected</c:if>>Pendente</option>
            <option value="ACTIVO" <c:if test="${estadoEscolhido == 'ACTIVO'}">selected</c:if>>Activa</option>
            <option value="BLOQUEADO" <c:if test="${estadoEscolhido == 'BLOQUEADO'}">selected</c:if>>Bloqueada</option>
        </select>
    </div>
    <div class="campo">
        <label for="perfil">Perfil</label>
        <select id="perfil" name="perfil">
            <option value="">Todos</option>
            <c:forEach var="p" items="${perfis}">
                <option value="<c:out value='${p.codigo}' />" <c:if test="${perfilEscolhido == p.codigo}">selected</c:if>><c:out value="${p.nome}" /></option>
            </c:forEach>
        </select>
    </div>
    <button type="submit" class="botao botao--secundario">Filtrar</button>
</form>

<c:choose>
    <c:when test="${empty contas}"><div class="vazio">Nenhum utilizador corresponde à pesquisa.</div></c:when>
    <c:otherwise>
        <div class="tabela-rolavel">
            <table class="tabela">
                <thead><tr><th>Nome</th><th>Nº</th><th>Email</th><th>Perfil</th><th>Estado</th><th>Criada em</th><th>Acções</th></tr></thead>
                <tbody>
                    <c:forEach var="u" items="${contas}">
                        <tr>
                            <td><a href="${base}/admin/contas/${u.id}"><c:out value="${u.nome}" /></a></td>
                            <td><c:out value="${u.numeroEstudante}" /></td>
                            <td><c:out value="${u.email}" /></td>
                            <td><c:out value="${u.papel}" /></td>
                            <td>
                                <c:choose>
                                    <c:when test="${u.estado == 'ACTIVO'}"><span class="etiqueta-estado etiqueta-estado--ok">Activa</span></c:when>
                                    <c:when test="${u.estado == 'PENDENTE'}"><span class="etiqueta-estado etiqueta-estado--aviso">Pendente</span></c:when>
                                    <c:otherwise><span class="etiqueta-estado etiqueta-estado--erro">Bloqueada</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td><c:out value="${u.criadoEmTexto}" /></td>
                            <td>
                                <div class="acoes">
                                    <a class="botao botao--secundario botao--pequeno" href="${base}/admin/contas/${u.id}">Editar</a>
                                    <c:if test="${u.estado == 'PENDENTE'}">
                                        <form method="post" action="${base}/admin/contas">
                                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                                            <input type="hidden" name="id" value="${u.id}"><input type="hidden" name="accao" value="aprovar">
                                            <button class="botao botao--primario botao--pequeno botao--auto">Aprovar</button>
                                        </form>
                                    </c:if>
                                    <c:if test="${u.estado == 'BLOQUEADO'}">
                                        <form method="post" action="${base}/admin/contas">
                                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                                            <input type="hidden" name="id" value="${u.id}"><input type="hidden" name="accao" value="reactivar">
                                            <button class="botao botao--secundario botao--pequeno">Reactivar</button>
                                        </form>
                                    </c:if>
                                    <c:if test="${u.estado != 'BLOQUEADO' and u.id != utilizador.id}">
                                        <form method="post" action="${base}/admin/contas">
                                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                                            <input type="hidden" name="id" value="${u.id}"><input type="hidden" name="accao" value="bloquear">
                                            <button class="botao botao--perigo botao--pequeno">Bloquear</button>
                                        </form>
                                    </c:if>
                                    <form method="post" action="${base}/admin/contas">
                                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                                        <input type="hidden" name="id" value="${u.id}"><input type="hidden" name="accao" value="repor">
                                        <button class="botao botao--secundario botao--pequeno">Repor password</button>
                                    </form>
                                    <c:if test="${u.id != utilizador.id}">
                                        <form method="post" action="${base}/admin/contas" onsubmit="return confirm('Eliminar esta conta?');">
                                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
                                            <input type="hidden" name="id" value="${u.id}"><input type="hidden" name="accao" value="apagar">
                                            <button class="botao botao--perigo botao--pequeno">Eliminar</button>
                                        </form>
                                    </c:if>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
