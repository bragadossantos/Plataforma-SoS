<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt">
<head>
    <meta charset="UTF-8">
    <title>Sistema de demonstração</title>
</head>
<body>
    <h1>Sistema de demonstração (de um colega)</h1>
    <p>Se estás a ler isto, o deploy feito pela Plataforma SoS funcionou.</p>
    <p>Contexto desta aplicação: <code>${pageContext.request.contextPath}</code></p>
    <p><a href="${pageContext.request.contextPath}/health">/health</a></p>
</body>
</html>
