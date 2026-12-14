package ao.sos.hub.model;

import ao.sos.hub.util.Datas;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * DTO (Data Transfer Object) de utilizador: transporta os dados entre a BD (UserDAO), o serviço de
 * autenticação e as páginas JSP, sem lógica de negócio. É Serializable para poder ficar na sessão HTTP.
 * O campo {@code senha} guarda o hash PBKDF2, nunca a password em texto, e não segue para a sessão
 * (ver {@link #semSenha()}).
 */
public class UserDTO implements Serializable {

    private static final long serialVersionUID = 2L;

    public static final String ESTADO_PENDENTE = "PENDENTE";
    public static final String ESTADO_ACTIVO = "ACTIVO";
    public static final String ESTADO_BLOQUEADO = "BLOQUEADO";

    private Long id;
    private String nome;
    private String numeroEstudante;
    private String email;
    private String senha;
    private String papel;      // "ADMIN" ou "AUTOR"
    private String estado;     // PENDENTE, ACTIVO ou BLOQUEADO
    private LocalDateTime criadoEm;

    public UserDTO() {
    }

    public UserDTO(Long id, String nome, String numeroEstudante, String email, String papel, boolean activo) {
        this.id = id;
        this.nome = nome;
        this.numeroEstudante = numeroEstudante;
        this.email = email;
        this.papel = papel;
        setActivo(activo);
    }

    public UserDTO(Long id, String nome, String numeroEstudante, String email, String senha, String papel,
            boolean activo) {
        this(id, nome, numeroEstudante, email, papel, activo);
        this.senha = senha;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getNumeroEstudante() {
        return numeroEstudante;
    }

    public void setNumeroEstudante(String numeroEstudante) {
        this.numeroEstudante = numeroEstudante;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /** Hash PBKDF2 da password (nunca a password em texto). */
    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getPapel() {
        return papel;
    }

    public void setPapel(String papel) {
        this.papel = papel;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isActivo() {
        return ESTADO_ACTIVO.equals(estado);
    }

    public void setActivo(boolean activo) {
        this.estado = activo ? ESTADO_ACTIVO : ESTADO_PENDENTE;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(papel);
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public String getCriadoEmTexto() {
        return Datas.formatar(criadoEm);
    }

    /** Cópia sem o hash da password: é a que se guarda na sessão e se mostra nas páginas. */
    public UserDTO semSenha() {
        UserDTO copia = new UserDTO();
        copia.id = id;
        copia.nome = nome;
        copia.numeroEstudante = numeroEstudante;
        copia.email = email;
        copia.papel = papel;
        copia.estado = estado;
        copia.criadoEm = criadoEm;
        return copia;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserDTO outro = (UserDTO) o;
        return Objects.equals(id, outro.id) && Objects.equals(email, outro.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }

    @Override
    public String toString() {
        return "UserDTO{id=" + id + ", nome='" + nome + "', numeroEstudante='" + numeroEstudante
                + "', email='" + email + "', papel='" + papel + "', estado='" + estado + "'}";
    }
}
