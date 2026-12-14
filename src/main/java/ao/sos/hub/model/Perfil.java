package ao.sos.hub.model;

import java.util.Set;

/** Um perfil de utilizador (ex.: ADMIN, AUTOR) e as permissões que lhe foram dadas. */
public class Perfil {

    private final String codigo;
    private final String nome;
    private final String descricao;
    private final boolean sistema;
    private final Set<String> permissoes;
    private final long totalUtilizadores;

    public Perfil(String codigo, String nome, String descricao, boolean sistema, Set<String> permissoes,
            long totalUtilizadores) {
        this.codigo = codigo;
        this.nome = nome;
        this.descricao = descricao;
        this.sistema = sistema;
        this.permissoes = permissoes;
        this.totalUtilizadores = totalUtilizadores;
    }

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    /** Os perfis de sistema (ADMIN e AUTOR) não se podem apagar. */
    public boolean isSistema() { return sistema; }
    public Set<String> getPermissoes() { return permissoes; }
    public long getTotalUtilizadores() { return totalUtilizadores; }
    /** O perfil ADMIN tem sempre todas as permissões, para a plataforma nunca ficar sem administrador. */
    public boolean isFixo() { return "ADMIN".equals(codigo); }
}
