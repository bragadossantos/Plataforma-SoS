package ao.sos.hub.model;

/** Resultado de uma verificação do relatório de validação de um .war (V1 a V8). */
public class ItemValidacao {

    public enum Nivel { OK, AVISO, ERRO }

    private final Nivel nivel;
    private final String codigo;
    private final String titulo;
    private final String detalhe;

    public ItemValidacao(Nivel nivel, String codigo, String titulo, String detalhe) {
        this.nivel = nivel;
        this.codigo = codigo;
        this.titulo = titulo;
        this.detalhe = detalhe;
    }

    public Nivel getNivel() { return nivel; }
    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public String getDetalhe() { return detalhe; }

    public String getTextoNivel() {
        return switch (nivel) {
            case OK -> "OK";
            case AVISO -> "Aviso";
            case ERRO -> "Erro";
        };
    }

    public String getClasse() {
        return switch (nivel) {
            case OK -> "etiqueta-estado--ok";
            case AVISO -> "etiqueta-estado--aviso";
            case ERRO -> "etiqueta-estado--erro";
        };
    }

    /** Uma linha por item, para guardar na BD: NIVEL|CODIGO|TITULO|DETALHE. */
    public String serializar() {
        return nivel + "|" + codigo + "|" + limpar(titulo) + "|" + limpar(detalhe);
    }

    public static ItemValidacao ler(String linha) {
        String[] p = linha.split("\\|", 4);
        if (p.length < 4) {
            return new ItemValidacao(Nivel.AVISO, "?", linha, "");
        }
        return new ItemValidacao(Nivel.valueOf(p[0]), p[1], p[2], p[3]);
    }

    private static String limpar(String texto) {
        return texto == null ? "" : texto.replace('|', '/').replace('\n', ' ').replace('\r', ' ');
    }
}
