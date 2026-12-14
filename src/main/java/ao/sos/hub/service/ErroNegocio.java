package ao.sos.hub.service;

/** Um pedido que não pode ser aceite (dados inválidos, regra violada). A mensagem é para o utilizador. */
public class ErroNegocio extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ErroNegocio(String mensagem) {
        super(mensagem);
    }
}
