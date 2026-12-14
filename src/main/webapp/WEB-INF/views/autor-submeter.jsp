<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/partials/inicio.jsp">
    <jsp:param name="titulo" value="Submeter sistema" />
    <jsp:param name="activo" value="submeter" />
</jsp:include>

<div class="formulario">
    <h1>Submeter sistema</h1>
    <p class="subtitulo">Envia o <code>.war</code> do teu sistema. A plataforma valida-o logo e mostra o relatório;
        depois o administrador aprova e implanta.</p>

    <c:if test="${not empty erro}">
        <p class="aviso aviso--erro" role="alert"><c:out value="${erro}" /></p>
    </c:if>

    <details class="bloco">
        <summary>Antes de submeter</summary>
        <ul>
            <li>Tem de correr em Tomcat 10.1: usa <code>jakarta.servlet</code>, nunca <code>javax.servlet</code>.</li>
            <li>Java 17 ou 21 (no máximo 21). Ficheiro até 50 MB.</li>
            <li>Todos os links usam o <em>context path</em>; o sistema vai correr em <code>/&lt;identificador&gt;/</code>.</li>
            <li>Junta <code>WEB-INF/sos.properties</code> e, se possível, um endpoint <code>/health</code> que responda <code>OK</code>.</li>
            <li>Se usas base de dados, envia também o script <code>.sql</code> (só tabelas e dados, sem <code>CREATE DATABASE</code>).</li>
        </ul>
    </details>

    <form method="post" action="${base}/autor/submeter" enctype="multipart/form-data" id="form-submeter">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}' />">

        <div class="opcoes" role="radiogroup" aria-label="Tipo de sistema">
            <label><input type="radio" name="tipo" value="INTERNO" <c:if test="${valores.tipo != 'EXTERNO'}">checked</c:if>> Enviar um .war para alojar aqui</label>
            <label><input type="radio" name="tipo" value="EXTERNO" <c:if test="${valores.tipo == 'EXTERNO'}">checked</c:if>> Já está alojado noutro servidor (só o URL)</label>
        </div>

        <div class="campo-duplo">
            <div class="campo">
                <label for="nome">Nome do sistema</label>
                <input id="nome" name="nome" type="text" required minlength="3" maxlength="120" value="<c:out value='${valores.nome}' />">
            </div>
            <div class="campo">
                <label for="slug">Identificador (slug)</label>
                <input id="slug" name="slug" type="text" required pattern="[a-z][a-z0-9\-]{2,30}" maxlength="31" autocapitalize="none"
                       value="<c:out value='${valores.slug}' />">
                <small>Minúsculas, números e hífen. Será o endereço: /biblioteca/</small>
            </div>
        </div>
        <div class="campo">
            <label for="descricao">Descrição</label>
            <textarea id="descricao" name="descricao" required minlength="10" maxlength="2000"><c:out value="${valores.descricao}" /></textarea>
        </div>
        <div class="campo-duplo">
            <div class="campo">
                <label for="categoria">Categoria</label>
                <input id="categoria" name="categoria" type="text" list="categorias-sugeridas" maxlength="60" value="<c:out value='${valores.categoria}' />">
                <datalist id="categorias-sugeridas">
                    <option value="Educação"><option value="Saúde"><option value="Gestão"><option value="Comércio"><option value="Outros">
                </datalist>
            </div>
            <div class="campo">
                <label for="autores">Autores</label>
                <input id="autores" name="autores" type="text" required maxlength="300"
                       value="<c:out value='${empty valores.autores ? utilizador.nome : valores.autores}' />">
                <small>Ex.: Ana Silva (2023001); João Pedro (2023045)</small>
            </div>
        </div>
        <div class="campo">
            <label for="demoCredenciais">Acesso de demonstração (opcional)</label>
            <input id="demoCredenciais" name="demoCredenciais" type="text" maxlength="300" value="<c:out value='${valores.demoCredenciais}' />">
            <small>Ex.: utilizador admin / password admin123. É mostrado a quem abrir a página do sistema.</small>
        </div>

        <div id="campos-interno">
            <div class="campo">
                <label for="war">Ficheiro .war</label>
                <input id="war" name="war" type="file" accept=".war">
            </div>
            <div class="campo">
                <label for="sql">Script .sql (opcional)</label>
                <input id="sql" name="sql" type="file" accept=".sql">
            </div>
        </div>
        <div id="campos-externo" hidden>
            <div class="campo">
                <label for="urlExterna">URL do sistema</label>
                <input id="urlExterna" name="urlExterna" type="url" maxlength="300" placeholder="https://" value="<c:out value='${valores.urlExterna}' />">
            </div>
        </div>

        <button type="submit" class="botao botao--primario botao--auto">Submeter</button>
    </form>
</div>

<script src="${base}/static/js/submeter.js?v=${applicationScope.versaoRecursos}"></script>
<jsp:include page="/WEB-INF/views/partials/fim.jsp" />
