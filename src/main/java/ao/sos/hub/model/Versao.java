package ao.sos.hub.model;

import ao.sos.hub.util.Datas;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Uma versão (um .war submetido) de um sistema. */
public class Versao {

    private final long id;
    private final long sistemaId;
    private final int numero;
    private final String ficheiro;
    private final long tamanho;
    private final String sha256;
    private final String notas;
    private final String estado;
    private final String validacao;
    private final String scriptSql;
    private final LocalDateTime criadoEm;

    public Versao(long id, long sistemaId, int numero, String ficheiro, long tamanho, String sha256, String notas,
            String estado, String validacao, String scriptSql, LocalDateTime criadoEm) {
        this.id = id;
        this.sistemaId = sistemaId;
        this.numero = numero;
        this.ficheiro = ficheiro;
        this.tamanho = tamanho;
        this.sha256 = sha256;
        this.notas = notas;
        this.estado = estado;
        this.validacao = validacao;
        this.scriptSql = scriptSql;
        this.criadoEm = criadoEm;
    }

    public long getId() { return id; }
    public long getSistemaId() { return sistemaId; }
    public int getNumero() { return numero; }
    public String getFicheiro() { return ficheiro; }
    public long getTamanho() { return tamanho; }
    public String getSha256() { return sha256; }
    public String getNotas() { return notas; }
    public String getEstado() { return estado; }
    public String getScriptSql() { return scriptSql; }
    public String getCriadoEmTexto() { return Datas.formatar(criadoEm); }

    public String getTamanhoTexto() {
        if (tamanho < 1024) {
            return tamanho + " B";
        }
        double kb = tamanho / 1024.0;
        return kb < 1024 ? String.format("%.1f KB", kb) : String.format("%.1f MB", kb / 1024.0);
    }

    public List<ItemValidacao> getRelatorio() {
        List<ItemValidacao> itens = new ArrayList<>();
        if (validacao != null) {
            for (String linha : validacao.split("\\r?\\n")) {
                if (!linha.isBlank()) {
                    itens.add(ItemValidacao.ler(linha));
                }
            }
        }
        return itens;
    }

    public boolean isPorAprovar() {
        return "VALIDADA".equals(estado);
    }

    public String getEstadoTexto() {
        return switch (estado) {
            case "SUBMETIDA" -> "Submetida";
            case "VALIDADA" -> "Validada";
            case "REJEITADA" -> "Rejeitada";
            case "ACTIVA" -> "Activa";
            case "SUBSTITUIDA" -> "Substituída";
            case "FALHOU" -> "Falhou o deploy";
            default -> estado;
        };
    }

    public String getClasseEstado() {
        return switch (estado) {
            case "ACTIVA" -> "etiqueta-estado--ok";
            case "VALIDADA", "SUBMETIDA" -> "etiqueta-estado--aviso";
            case "REJEITADA", "FALHOU" -> "etiqueta-estado--erro";
            default -> "etiqueta-estado--neutro";
        };
    }
}
