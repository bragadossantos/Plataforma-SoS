<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="Perfis e permissões" />
    <jsp:param name="activo" value="admin-perfis" />
</jsp:include>

<div class="cabeca-pagina"><h1>Perfis e permissões</h1></div>
<p class="subtitulo">Cada utilizador tem um perfil, e cada perfil tem as permissões que marcares aqui. As alterações valem logo no
    pedido seguinte de cada utilizador. O perfil Administrador tem sempre todas as permissões.</p>

<c:forEach var="p" items="${perfis}">
    <section class="bloco" aria-labelledby="perfil-${p.codigo}">
        <h2 id="perfil-${p.codigo}"><c:out value="${p.nome}" /> <span class="meta">(<c:out value="${p.codigo}" />, <c:out value="${p.totalUtilizadores}" /> utilizador(es))</span></h2>
        <form method="post" action="${base}/admin/perfis">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
            <input type="hidden" name="codigo" value="<c:out value='${p.codigo}' />">
            <div class="campo-duplo">
                <div class="campo">
                    <label for="nome-${p.codigo}">Nome</label>
                    <input id="nome-${p.codigo}" name="nome" type="text" required minlength="2" maxlength="60" value="<c:out value='${p.nome}' />">
                </div>
                <div class="campo">
                    <label for="desc-${p.codigo}">Descrição</label>
                    <input id="desc-${p.codigo}" name="descricao" type="text" maxlength="200" value="<c:out value='${p.descricao}' />">
                </div>
            </div>
            <fieldset class="grupo-permissoes">
                <legend class="meta">Permissões</legend>
                <div class="grelha-permissoes">
                <c:forEach var="perm" items="${permissoes}">
                    <label>
                        <input type="checkbox" name="permissoes" value="${perm.codigo}"
                               <c:if test="${p.permissoes.contains(perm.codigo)}">checked</c:if>
                               <c:if test="${p.fixo}">disabled</c:if>>
                        <span><strong><c:out value="${perm.titulo}" /></strong> <span class="meta"> — <c:out value="${perm.descricao}" /></span></span>
                    </label>
                </c:forEach>
                </div>
            </fieldset>
            <div class="acoes">
                <button type="submit" name="accao" value="guardar" class="botao botao--primario botao--pequeno botao--auto">Guardar</button>
                <c:if test="${not p.sistema}">
                    <button type="submit" name="accao" value="apagar" class="botao botao--perigo botao--pequeno"
                            onclick="return confirm('Apagar este perfil?');">Apagar</button>
                </c:if>
            </div>
        </form>
    </section>
</c:forEach>

<section class="bloco formulario" aria-labelledby="novo-perfil">
    <h2 id="novo-perfil">Novo perfil</h2>
    <form method="post" action="${base}/admin/perfis">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">
        <input type="hidden" name="accao" value="criar">
        <div class="campo-duplo">
            <div class="campo">
                <label for="codigo">Código</label>
                <input id="codigo" name="codigo" type="text" required pattern="[A-Za-z][A-Za-z0-9_]{2,29}" maxlength="30">
                <small>Letras, números e _ (ex.: MONITOR).</small>
            </div>
            <div class="campo">
                <label for="nome">Nome</label>
                <input id="nome" name="nome" type="text" required minlength="2" maxlength="60">
            </div>
        </div>
        <div class="campo">
            <label for="descricao">Descrição</label>
            <input id="descricao" name="descricao" type="text" maxlength="200">
        </div>
        <fieldset class="grupo-permissoes">
            <legend class="meta">Permissões</legend>
            <div class="grelha-permissoes">
            <c:forEach var="perm" items="${permissoes}">
                <label>
                    <input type="checkbox" name="permissoes" value="${perm.codigo}">
                    <span><strong><c:out value="${perm.titulo}" /></strong> <span class="meta"> — <c:out value="${perm.descricao}" /></span></span>
                </label>
            </c:forEach>
            </div>
        </fieldset>
        <button type="submit" class="botao botao--primario botao--auto">Criar perfil</button>
    </form>
</section>

<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
