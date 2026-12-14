package ao.sos.hub.service;

import ao.sos.hub.dao.PerfilDAO;
import ao.sos.hub.model.Perfil;
import ao.sos.hub.model.Permissao;
import ao.sos.hub.util.Db;
import ao.sos.hub.util.ErroPlataforma;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/** Gestão de perfis e das permissões de cada perfil. */
public class PerfilService {

    private static final Pattern CODIGO = Pattern.compile("^[A-Z][A-Z0-9_]{2,29}$");

    private final PerfilDAO dao = new PerfilDAO();

    public void criar(String codigo, String nome, String descricao, Set<String> permissoes) {
        String c = codigo == null ? "" : codigo.trim().toUpperCase();
        if (!CODIGO.matcher(c).matches()) {
            throw new ErroNegocio("O código do perfil deve ter 3 a 30 caracteres: maiúsculas, números e _, a começar por letra.");
        }
        validarTexto(nome, descricao);
        Set<String> validas = validarPermissoes(permissoes);
        if (dao.existe(c)) {
            throw new ErroNegocio("Já existe um perfil com o código " + c + ".");
        }
        try {
            dao.criar(c, nome.trim(), vazioParaNulo(descricao));
        } catch (ErroPlataforma e) {
            if (Db.eDuplicado(e)) {
                throw new ErroNegocio("Já existe um perfil com o código " + c + ".");
            }
            throw e;
        }
        dao.definirPermissoes(c, validas);
    }

    /** Actualiza o nome, a descrição e as permissões. O perfil ADMIN mantém sempre todas as permissões. */
    public void actualizar(String codigo, String nome, String descricao, Set<String> permissoes) {
        Perfil perfil = obter(codigo);
        validarTexto(nome, descricao);
        Set<String> validas = validarPermissoes(permissoes);
        dao.actualizar(codigo, nome.trim(), vazioParaNulo(descricao));
        if (!perfil.isFixo()) {
            dao.definirPermissoes(codigo, validas);
        }
    }

    public void apagar(String codigo) {
        Perfil perfil = obter(codigo);
        if (perfil.isSistema()) {
            throw new ErroNegocio("Os perfis Administrador e Autor não se podem apagar.");
        }
        if (perfil.getTotalUtilizadores() > 0) {
            throw new ErroNegocio("Há " + perfil.getTotalUtilizadores() + " utilizador(es) com este perfil; muda-lhes o perfil primeiro.");
        }
        dao.apagar(codigo);
    }

    public Perfil obter(String codigo) {
        return dao.porCodigo(codigo).orElseThrow(() -> new ErroNegocio("O perfil não existe."));
    }

    private static void validarTexto(String nome, String descricao) {
        if (nome == null || nome.trim().length() < 2 || nome.trim().length() > 60) {
            throw new ErroNegocio("O nome do perfil deve ter 2 a 60 caracteres.");
        }
        if (descricao != null && descricao.length() > 200) {
            throw new ErroNegocio("A descrição tem mais de 200 caracteres.");
        }
    }

    private static Set<String> validarPermissoes(Set<String> permissoes) {
        Set<String> validas = new HashSet<>();
        if (permissoes != null) {
            for (String p : permissoes) {
                if (!Permissao.existe(p)) {
                    throw new ErroNegocio("Permissão desconhecida: " + p);
                }
                validas.add(p);
            }
        }
        return validas;
    }

    private static String vazioParaNulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
