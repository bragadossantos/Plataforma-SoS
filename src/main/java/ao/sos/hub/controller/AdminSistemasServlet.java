package ao.sos.hub.controller;

import ao.sos.hub.dao.EventoDAO;
import ao.sos.hub.dao.SistemaDAO;
import ao.sos.hub.dao.VersaoDAO;
import ao.sos.hub.model.Sistema;
import ao.sos.hub.service.Auditar;
import ao.sos.hub.service.BaseDadosColegaService;
import ao.sos.hub.service.DeployService;
import ao.sos.hub.service.DeployService.Resultado;
import ao.sos.hub.service.ErroNegocio;
import ao.sos.hub.service.Eventos;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

/** Gestão dos sistemas pelo administrador: aprovar e implantar (RF22), parar, iniciar, recarregar e remover (RF23). */
@WebServlet(name = "AdminSistemasServlet", urlPatterns = "/admin/sistemas/*")
public class AdminSistemasServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final SistemaDAO sistemas = new SistemaDAO();
    private static final Set<String> ESTADOS = Set.of("SUBMETIDA", "VALIDADA", "REJEITADA", "ACTIVA", "PARADA", "FALHOU", "REMOVIDA");

    private final VersaoDAO versoes = new VersaoDAO();
    private final EventoDAO eventos = new EventoDAO();
    private final DeployService deploy = new DeployService();
    private final BaseDadosColegaService baseDados = new BaseDadosColegaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String caminho = req.getPathInfo();
        if (caminho == null || caminho.equals("/")) {
            String estado = parametro(req, "estado");
            req.setAttribute("todos", sistemas.pesquisar(parametro(req, "q"), ESTADOS.contains(estado) ? estado : "", null));
            req.setAttribute("q", parametro(req, "q"));
            req.setAttribute("estadoEscolhido", estado);
            mostrar(req, resp, "admin-sistemas.jsp");
            return;
        }
        Optional<Sistema> encontrado = idDoCaminho(caminho).flatMap(sistemas::porId);
        if (encontrado.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("sistema", encontrado.get());
        req.setAttribute("versoes", versoes.doSistema(encontrado.get().getId()));
        req.setAttribute("eventos", eventos.doSistema(encontrado.get().getId()));
        mostrar(req, resp, "admin-sistema.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!csrfValido(req, resp)) {
            return;
        }
        Optional<Long> id = idDoCaminho(req.getPathInfo());
        if (id.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String accao = parametro(req, "accao");
        try {
            Sistema s = deploy.sistema(id.get());
            Resultado resultado = executar(req, accao, s);
            Auditar.registar(req, "SISTEMA_" + accao.toUpperCase(),
                    s.getSlug() + (resultado.ok() ? " — ok" : " — falhou: " + resultado.mensagem()));
            Eventos.registar(req, s.getId(), eventoDe(accao, resultado.ok()), resultado.ok() ? resumo(accao, resultado.mensagem()) : resultado.mensagem());
            mensagem(req, resultado.ok() ? "ok" : "erro", resultado.mensagem());
        } catch (ErroNegocio e) {
            mensagem(req, "erro", e.getMessage());
        }
        redireccionar(req, resp, "/admin/sistemas/" + id.get());
    }

    private Resultado executar(HttpServletRequest req, String accao, Sistema s) {
        return switch (accao) {
            case "aprovar" -> deploy.aprovar(numero(parametro(req, "versao")));
            case "aprovar-externo" -> deploy.aprovarExterno(s.getId());
            case "rejeitar" -> {
                String versao = parametro(req, "versao");
                deploy.rejeitar(s.getId(), versao.isEmpty() ? null : numero(versao), parametro(req, "motivo"));
                yield new Resultado(true, "Submissão rejeitada.");
            }
            case "criar-bd" -> {
                BaseDadosColegaService.Credenciais c = baseDados.criar(s);
                yield new Resultado(true, "Base " + c.baseDados() + " criada. Utilizador: " + c.utilizador()
                        + " · password: " + c.password() + " · URL: " + c.urlJdbc()
                        + " (a password só aparece agora; entrega-a em privado). " + c.aviso());
            }
            case "parar" -> deploy.parar(s.getId());
            case "iniciar" -> deploy.iniciar(s.getId());
            case "recarregar" -> deploy.recarregar(s.getId());
            case "remover" -> deploy.remover(s.getId());
            default -> throw new ErroNegocio("Acção desconhecida.");
        };
    }

    private static String eventoDe(String accao, boolean ok) {
        String evento = switch (accao) {
            case "aprovar" -> "Aprovado e implantado";
            case "aprovar-externo" -> "Publicado no portal";
            case "rejeitar" -> "Rejeitado pelo administrador";
            case "parar" -> "Parado";
            case "iniciar" -> "Iniciado";
            case "recarregar" -> "Recarregado";
            case "remover" -> "Removido";
            case "criar-bd" -> "Base de dados criada";
            default -> accao;
        };
        return ok ? evento : "Falhou: " + evento.toLowerCase();
    }

    /** O resumo do evento não leva a password da base de dados que a mensagem mostra ao administrador. */
    private static String resumo(String accao, String mensagem) {
        return "criar-bd".equals(accao) ? "Base de dados e utilizador criados." : mensagem;
    }

    private Optional<Long> idDoCaminho(String caminho) {
        if (caminho == null || caminho.length() < 2) {
            return Optional.empty();
        }
        try {
            return Optional.of(Long.parseLong(caminho.substring(1)));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
