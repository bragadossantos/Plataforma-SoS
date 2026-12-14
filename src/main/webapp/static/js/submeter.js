// Mostra os campos certos conforme o tipo de sistema (com .war ou só URL externo).
(function () {
    var radios = document.querySelectorAll('input[name="tipo"]');
    var interno = document.getElementById('campos-interno');
    var externo = document.getElementById('campos-externo');
    var war = document.getElementById('war');
    var url = document.getElementById('urlExterna');
    if (!radios.length || !interno || !externo) {
        return;
    }
    function actualizar() {
        var ehExterno = document.querySelector('input[name="tipo"]:checked').value === 'EXTERNO';
        interno.hidden = ehExterno;
        externo.hidden = !ehExterno;
        war.required = !ehExterno;
        url.required = ehExterno;
    }
    radios.forEach(function (r) { r.addEventListener('change', actualizar); });
    actualizar();
})();
