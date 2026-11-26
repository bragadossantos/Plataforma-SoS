// Mostrar/ocultar a palavra-passe no formulário de login.
(function () {
    var botao = document.getElementById('mostrar');
    var campo = document.getElementById('password');
    if (!botao || !campo) {
        return;
    }
    botao.addEventListener('click', function () {
        var visivel = campo.type === 'text';
        campo.type = visivel ? 'password' : 'text';
        botao.textContent = visivel ? 'Mostrar' : 'Ocultar';
        botao.setAttribute('aria-pressed', String(!visivel));
    });
})();
