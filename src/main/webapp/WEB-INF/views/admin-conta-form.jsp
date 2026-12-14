<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="Utilizador" />
    <jsp:param name="activo" value="admin-contas" />
</jsp:include>

<p class="migalhas"><a href="${base}/admin/contas">Utilizadores</a> › <c:out value="${empty alvo ? 'Novo' : alvo.nome}" /></p>

<div class="formulario">
    <h1><c:out value="${empty alvo ? 'Criar utilizador' : 'Editar utilizador'}" /></h1>

    <c:if test="${not empty erro}">
        <p class="aviso aviso--erro" role="alert"><c:out value="${erro}" /></p>
    </c:if>

    <form method="post" action="${base}/admin/contas/${empty alvo ? 'novo' : alvo.id}">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
        <div class="campo">
            <label for="nome">Nome completo</label>
            <input id="nome" name="nome" type="text" required minlength="3" maxlength="120"
                   value="<c:out value='${not empty valores ? valores.nome : alvo.nome}' />">
        </div>
        <div class="campo-duplo">
            <div class="campo">
                <label for="numeroEstudante">Nº de estudante</label>
                <input id="numeroEstudante" name="numeroEstudante" type="text" required minlength="4" maxlength="20"
                       value="<c:out value='${not empty valores ? valores.numeroEstudante : alvo.numeroEstudante}' />">
            </div>
            <div class="campo">
                <label for="email">Email</label>
                <input id="email" name="email" type="email" required maxlength="160"
                       value="<c:out value='${not empty valores ? valores.email : alvo.email}' />">
            </div>
        </div>
        <div class="campo">
            <label for="perfil">Perfil</label>
            <c:set var="perfilActual" value="${not empty valores ? valores.perfil : (empty alvo ? 'AUTOR' : alvo.papel)}" />
            <select id="perfil" name="perfil" required>
                <c:forEach var="p" items="${perfis}">
                    <option value="<c:out value='${p.codigo}' />" <c:if test="${perfilActual == p.codigo}">selected</c:if>><c:out value="${p.nome}" /></option>
                </c:forEach>
            </select>
            <small>O perfil decide o que o utilizador pode fazer (ver Perfis).</small>
        </div>
        <c:if test="${empty alvo}">
            <div class="campo-duplo">
                <div class="campo">
                    <label for="password">Palavra-passe inicial</label>
                    <input id="password" name="password" type="password" required minlength="8" maxlength="128" autocomplete="new-password">
                </div>
                <div class="campo">
                    <label for="confirmacao">Repetir palavra-passe</label>
                    <input id="confirmacao" name="confirmacao" type="password" required minlength="8" maxlength="128" autocomplete="new-password">
                </div>
            </div>
        </c:if>
        <div class="acoes">
            <button type="submit" class="botao botao--primario botao--auto">Guardar</button>
            <a href="${base}/admin/contas">Cancelar</a>
        </div>
    </form>
</div>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
