package ao.sos.hub.model;

import ao.sos.hub.util.Datas;

import java.time.LocalDateTime;

/** Um sistema (de um colega) registado na plataforma. */
public class Sistema {

    private final long id;
    private final String slug;
    private final String nome;
    private final String descricao;
    private final String categoria;
    private final String tipo;
    private final String urlExterna;
    private final String demoCredenciais;
    private final String autores;
    private final String estado;
    private final String motivo;
    private final long autorId;
    private final String autorNome;
    private final String saude;
    private final Integer latenciaMs;
    private final LocalDateTime verificadoEm;
    private final LocalDateTime criadoEm;

    public Sistema(long id, String slug, String nome, String descricao, String categoria, String tipo,
            String urlExterna, String demoCredenciais, String autores, String estado, String motivo, long autorId,
            String autorNome, String saude, Integer latenciaMs, LocalDateTime verificadoEm, LocalDateTime criadoEm) {
        this.id = id;
        this.slug = slug;
        this.nome = nome;
        this.descricao = descricao;
        this.categoria = categoria;
        this.tipo = tipo;
        this.urlExterna = urlExterna;
        this.demoCredenciais = demoCredenciais;
        this.autores = autores;
        this.estado = estado;
        this.motivo = motivo;
        this.autorId = autorId;
        this.autorNome = autorNome;
        this.saude = saude;
        this.latenciaMs = latenciaMs;
        this.verificadoEm = verificadoEm;
        this.criadoEm = criadoEm;
    }

    public long getId() { return id; }
    public String getSlug() { return slug; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public String getCategoria() { return categoria; }
    public String getTipo() { return tipo; }
    public String getUrlExterna() { return urlExterna; }
    public String getDemoCredenciais() { return demoCredenciais; }
    public String getAutores() { return autores; }
    public String getEstado() { return estado; }
    public String getMotivo() { return motivo; }
    public long getAutorId() { return autorId; }
    public String getAutorNome() { return autorNome; }
    public String getSaude() { return saude; }
    public Integer getLatenciaMs() { return latenciaMs; }
    public String getVerificadoEmTexto() { return Datas.formatar(verificadoEm); }
    public String getCriadoEmTexto() { return Datas.formatar(criadoEm); }

    public boolean isExterno() {
        return "EXTERNO".equals(tipo);
    }

    /** O que aparece no portal: junta o estado do ciclo de vida com o resultado da monitorização. */
    public String getEstadoPublico() {
        return switch (estado) {
            case "PARADA" -> "Parado";
            case "ACTIVA" -> switch (saude) {
                case "NO_AR" -> "No ar";
                case "LENTO" -> "Lento";
                case "EM_BAIXO" -> "Em baixo";
                default -> "A verificar";
            };
            case "SUBMETIDA" -> "Submetido";
            case "VALIDADA" -> "Validado, à espera de aprovação";
            case "REJEITADA" -> "Rejeitado";
            case "FALHOU" -> "Falhou o deploy";
            case "REMOVIDA" -> "Removido";
            default -> estado;
        };
    }

    /** Classe CSS da etiqueta de estado (a cor nunca vai sozinha: o texto está sempre ao lado). */
    public String getClasseEstado() {
        return switch (getEstadoPublico()) {
            case "No ar" -> "etiqueta-estado--ok";
            case "Lento", "Validado, à espera de aprovação", "A verificar", "Submetido" -> "etiqueta-estado--aviso";
            case "Em baixo", "Rejeitado", "Falhou o deploy" -> "etiqueta-estado--erro";
            default -> "etiqueta-estado--neutro";
        };
    }

    public boolean isPublico() {
        return "ACTIVA".equals(estado) || "PARADA".equals(estado);
    }
}
