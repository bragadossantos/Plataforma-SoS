<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="Criar conta" />
</jsp:include>

<div class="formulario">
    <h1>Criar conta de autor</h1>
    <p class="subtitulo">A conta fica pendente até o administrador a aprovar. Depois podes submeter o teu sistema.</p>

    <c:if test="${not empty erro}">
        <p class="aviso aviso--erro" role="alert"><c:out value="${erro}" /></p>
    </c:if>

    <form method="post" action="${base}/registo">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
        <div class="campo">
            <label for="nome">Nome completo</label>
            <input id="nome" name="nome" type="text" required minlength="3" maxlength="120" autocomplete="name"
                   value="<c:out value='${nome}' />">
        </div>
        <div class="campo-duplo">
            <div class="campo">
                <label for="numeroEstudante">Nº de estudante</label>
                <input id="numeroEstudante" name="numeroEstudante" type="text" required minlength="4" maxlength="20"
                       value="<c:out value='${numeroEstudante}' />">
            </div>
            <div class="campo">
                <label for="email">Email institucional</label>
                <input id="email" name="email" type="email" required maxlength="160" autocomplete="email"
                       value="<c:out value='${email}' />">
            </div>
        </div>
        <div class="campo-duplo">
            <div class="campo">
                <label for="password">Palavra-passe</label>
                <input id="password" name="password" type="password" required minlength="8" maxlength="128" autocomplete="new-password">
                <small>Mínimo 8 caracteres.</small>
            </div>
            <div class="campo">
                <label for="confirmacao">Repetir palavra-passe</label>
                <input id="confirmacao" name="confirmacao" type="password" required minlength="8" maxlength="128" autocomplete="new-password">
            </div>
        </div>
        <button type="submit" class="botao botao--primario botao--auto">Criar conta</button>
    </form>
    <p class="ajuda">Já tens conta? <a href="${base}/login">Entrar</a>.</p>
</div>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
