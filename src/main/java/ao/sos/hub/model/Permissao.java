package ao.sos.hub.model;

/** Permissões da plataforma. Cada perfil recebe um subconjunto delas (tabela perfil_permissoes). */
public enum Permissao {

    CONTAS_GERIR("Gerir utilizadores", "Criar, editar, activar, bloquear e eliminar contas e repor passwords."),
    PERFIS_GERIR("Gerir perfis e permissões", "Criar perfis e decidir o que cada perfil pode fazer."),
    SISTEMAS_SUBMETER("Submeter os seus sistemas", "Submeter, editar e acompanhar os sistemas de que é autor."),
    SISTEMAS_GERIR("Gerir todos os sistemas", "Aprovar, implantar, parar, iniciar, recarregar e remover qualquer sistema."),
    AUDITORIA_VER("Ver a auditoria", "Consultar o registo de quem fez o quê e quando.");

    private final String titulo;
    private final String descricao;

    Permissao(String titulo, String descricao) {
        this.titulo = titulo;
        this.descricao = descricao;
    }

    public String getCodigo() {
        return name();
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public static boolean existe(String codigo) {
        for (Permissao p : values()) {
            if (p.name().equals(codigo)) {
                return true;
            }
        }
        return false;
    }
}
