<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="Editar sistema" />
    <jsp:param name="activo" value="meus" />
</jsp:include>

<p class="migalhas"><a href="${base}/autor/sistemas">Os meus sistemas</a> ›
    <a href="${base}/autor/sistemas/${sistema.id}"><c:out value="${sistema.nome}" /></a> › Editar</p>

<div class="formulario">
    <h1>Editar dados do sistema</h1>
    <p class="subtitulo">O identificador <code><c:out value="${sistema.slug}" /></code> não se pode mudar: é o endereço do sistema.</p>

    <c:if test="${not empty erro}">
        <p class="aviso aviso--erro" role="alert"><c:out value="${erro}" /></p>
    </c:if>

    <form method="post" action="${base}/autor/sistemas/${sistema.id}/editar">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
        <div class="campo">
            <label for="nome">Nome do sistema</label>
            <input id="nome" name="nome" type="text" required minlength="3" maxlength="120"
                   value="<c:out value='${not empty valores ? valores.nome : sistema.nome}' />">
        </div>
        <div class="campo">
            <label for="descricao">Descrição</label>
            <textarea id="descricao" name="descricao" required minlength="10" maxlength="2000"><c:out value="${not empty valores ? valores.descricao : sistema.descricao}" /></textarea>
        </div>
        <div class="campo-duplo">
            <div class="campo">
                <label for="categoria">Categoria</label>
                <input id="categoria" name="categoria" type="text" maxlength="60"
                       value="<c:out value='${not empty valores ? valores.categoria : sistema.categoria}' />">
            </div>
            <div class="campo">
                <label for="autores">Autores</label>
                <input id="autores" name="autores" type="text" required maxlength="300"
                       value="<c:out value='${not empty valores ? valores.autores : sistema.autores}' />">
            </div>
        </div>
        <div class="campo">
            <label for="demoCredenciais">Acesso de demonstração</label>
            <input id="demoCredenciais" name="demoCredenciais" type="text" maxlength="300"
                   value="<c:out value='${not empty valores ? valores.demoCredenciais : sistema.demoCredenciais}' />">
        </div>
        <c:if test="${sistema.externo}">
            <div class="campo">
                <label for="urlExterna">URL do sistema</label>
                <input id="urlExterna" name="urlExterna" type="url" required maxlength="300"
                       value="<c:out value='${not empty valores ? valores.urlExterna : sistema.urlExterna}' />">
            </div>
        </c:if>
        <div class="acoes">
            <button type="submit" class="botao botao--primario botao--auto">Guardar</button>
            <a href="${base}/autor/sistemas/${sistema.id}">Cancelar</a>
        </div>
    </form>
</div>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
