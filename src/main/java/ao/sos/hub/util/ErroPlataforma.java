package ao.sos.hub.util;

/** Falha de infraestrutura (BD, Tomcat, disco) com uma mensagem que se pode mostrar ao utilizador. */
public class ErroPlataforma extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ErroPlataforma(String mensagem) {
        super(mensagem);
    }

    public ErroPlataforma(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
