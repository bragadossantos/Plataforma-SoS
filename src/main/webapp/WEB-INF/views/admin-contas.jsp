<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="Contas" />
    <jsp:param name="activo" value="admin-contas" />
</jsp:include>

<div class="cabeca-pagina"><h1>Contas</h1></div>

<div class="tabela-rolavel">
    <table class="tabela">
        <thead><tr><th>Nome</th><th>Nº</th><th>Email</th><th>Papel</th><th>Estado</th><th>Criada em</th><th>Acções</th></tr></thead>
        <tbody>
            <c:forEach var="u" items="${contas}">
                <tr>
                    <td><c:out value="${u.nome}" /></td>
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
                        </div>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
