package ao.sos.hub.service;

import ao.sos.hub.dao.SistemaDAO;
import ao.sos.hub.dao.VersaoDAO;
import ao.sos.hub.infra.MonitorSaude;
import ao.sos.hub.infra.TomcatManagerClient;
import ao.sos.hub.infra.TomcatManagerClient.Resposta;
import ao.sos.hub.model.Sistema;
import ao.sos.hub.model.Versao;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Aprovação e ciclo de vida dos sistemas no Tomcat (RF22, RF23): deploy, parar, iniciar, recarregar, remover. */
public class DeployService {

    public record Resultado(boolean ok, String mensagem) {
    }

    private static final Logger LOG = Logger.getLogger(DeployService.class.getName());

    private final SistemaDAO sistemas = new SistemaDAO();
    private final VersaoDAO versoes = new VersaoDAO();
    private final TomcatManagerClient tomcat = new TomcatManagerClient();

    public Sistema sistema(long id) {
        return sistemas.porId(id).orElseThrow(() -> new ErroNegocio("O sistema não existe."));
    }

    /** O administrador aprova uma versão validada: implanta o .war no Tomcat. */
    public Resultado aprovar(long versaoId) {
        Versao versao = versoes.porId(versaoId).orElseThrow(() -> new ErroNegocio("A versão não existe."));
        Sistema s = sistema(versao.getSistemaId());
        if (!versao.isPorAprovar()) {
            throw new ErroNegocio("Só se aprovam versões validadas.");
        }
        if (!Files.isRegularFile(Path.of(versao.getFicheiro()))) {
            throw new ErroNegocio("O ficheiro desta versão já não existe no servidor.");
        }

        Resposta resposta = tomcat.deploy(s.getSlug(), Path.of(versao.getFicheiro()));
        if (!resposta.ok()) {
            versoes.definirEstado(versao.getId(), "FALHOU");
            if (!s.isPublico()) {
                sistemas.definirEstado(s.getId(), "FALHOU", cortar(resposta.texto()));
            }
            return new Resultado(false, "O deploy falhou: " + resposta.texto());
        }
        versoes.definirEstado(versao.getId(), "ACTIVA");
        versoes.substituirActivas(s.getId(), versao.getId());
        sistemas.definirEstado(s.getId(), "ACTIVA", null);
        sistemas.limparSaude(s.getId());
        verificarAgora(s.getId());
        return new Resultado(true, "Versão " + versao.getNumero() + " implantada em /" + s.getSlug() + "/.");
    }

    public Resultado aprovarExterno(long sistemaId) {
        Sistema s = sistema(sistemaId);
        if (!s.isExterno() || !"VALIDADA".equals(s.getEstado())) {
            throw new ErroNegocio("Só se aprovam sistemas externos à espera de aprovação.");
        }
        sistemas.definirEstado(s.getId(), "ACTIVA", null);
        verificarAgora(s.getId());
        return new Resultado(true, "Sistema externo publicado no portal.");
    }

    public void rejeitar(long sistemaId, Long versaoId, String motivo) {
        Sistema s = sistema(sistemaId);
        String razao = motivo == null || motivo.isBlank() ? "Rejeitado pelo administrador." : cortar(motivo.trim());
        if (versaoId != null) {
            versoes.definirEstado(versaoId, "REJEITADA");
        }
        if (!s.isPublico()) {
            sistemas.definirEstado(s.getId(), "REJEITADA", razao);
        }
    }

    public Resultado parar(long sistemaId) {
        Sistema s = sistema(sistemaId);
        exigir(s, "ACTIVA");
        Resposta r = s.isExterno() ? new Resposta(true, "OK") : tomcat.parar(s.getSlug());
        if (r.ok()) {
            sistemas.definirEstado(s.getId(), "PARADA", null);
        }
        return resultado(r, "Sistema parado.");
    }

    public Resultado iniciar(long sistemaId) {
        Sistema s = sistema(sistemaId);
        exigir(s, "PARADA");
        Resposta r = s.isExterno() ? new Resposta(true, "OK") : tomcat.iniciar(s.getSlug());
        if (r.ok()) {
            sistemas.definirEstado(s.getId(), "ACTIVA", null);
            sistemas.limparSaude(s.getId());
            verificarAgora(s.getId());
        }
        return resultado(r, "Sistema iniciado.");
    }

    public Resultado recarregar(long sistemaId) {
        Sistema s = sistema(sistemaId);
        exigir(s, "ACTIVA");
        if (s.isExterno()) {
            throw new ErroNegocio("Sistemas externos não se recarregam.");
        }
        return resultado(tomcat.recarregar(s.getSlug()), "Sistema recarregado.");
    }

    public Resultado remover(long sistemaId) {
        Sistema s = sistema(sistemaId);
        exigir(s, "ACTIVA", "PARADA", "FALHOU");
        Resposta r = s.isExterno() ? new Resposta(true, "OK") : tomcat.remover(s.getSlug());
        // Se o Tomcat já não tem o contexto, o objectivo (sistema fora do ar) está cumprido.
        boolean jaNaoExiste = !r.ok() && r.texto().contains("No context exists");
        if (r.ok() || jaNaoExiste) {
            sistemas.definirEstado(s.getId(), "REMOVIDA", null);
            sistemas.limparSaude(s.getId());
            return new Resultado(true, "Sistema removido do Tomcat e do portal.");
        }
        return resultado(r, "");
    }

    private void verificarAgora(long sistemaId) {
        try {
            sistemas.porId(sistemaId).ifPresent(MonitorSaude::verificar);
        } catch (RuntimeException e) {
            LOG.log(Level.WARNING, "Verificação imediata falhou: " + e.getMessage());
        }
    }

    private static void exigir(Sistema s, String... estados) {
        for (String estado : estados) {
            if (estado.equals(s.getEstado())) {
                return;
            }
        }
        throw new ErroNegocio("Esta acção não é possível com o sistema no estado \"" + s.getEstadoPublico() + "\".");
    }

    private static Resultado resultado(Resposta r, String sucesso) {
        return r.ok() ? new Resultado(true, sucesso) : new Resultado(false, "O Tomcat respondeu: " + r.texto());
    }

    private static String cortar(String texto) {
        return texto.length() > 500 ? texto.substring(0, 500) : texto;
    }
}
