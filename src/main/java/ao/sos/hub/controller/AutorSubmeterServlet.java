package ao.sos.hub.controller;

import ao.sos.hub.dao.SistemaDAO;
import ao.sos.hub.model.Permissao;
import ao.sos.hub.model.Sistema;
import ao.sos.hub.model.UserDTO;
import ao.sos.hub.service.Auditar;
import ao.sos.hub.service.ErroNegocio;
import ao.sos.hub.service.Eventos;
import ao.sos.hub.service.SubmissaoService;
import ao.sos.hub.service.SubmissaoService.Pedido;
import ao.sos.hub.service.SubmissaoService.Resultado;
import ao.sos.hub.service.SubmissaoService.Upload;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.util.Map;

/** Submissão de um sistema novo (RF20) ou de uma nova versão (RF24). O .war e o .sql chegam em multipart. */
@WebServlet(name = "AutorSubmeterServlet", urlPatterns = "/autor/submeter")
@MultipartConfig(maxFileSize = 50L * 1024 * 1024, maxRequestSize = 53L * 1024 * 1024, fileSizeThreshold = 1024 * 1024)
public class AutorSubmeterServlet extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final SubmissaoService submissao = new SubmissaoService();
    private final SistemaDAO sistemas = new SistemaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        mostrar(req, resp, "autor-submeter.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        UserDTO eu = utilizador(req);
        try {
            if (!csrfValido(req, resp)) {
                return;
            }
            Upload war = upload(req, "war", ".war");
            Upload sql = upload(req, "sql", ".sql");
            Resultado resultado;
            String idDoSistema = parametro(req, "sistema");
            if (idDoSistema.isEmpty()) {
                resultado = submissao.submeter(eu, pedido(req), war, sql);
                Auditar.registar(req, "SUBMISSAO", "Sistema novo: " + parametro(req, "slug"));
                Eventos.registar(req, resultado.sistemaId(), "Submetido", "Sistema submetido por " + eu.getNome() + ".");
                Eventos.registar(req, resultado.sistemaId(), resultado.aprovado() ? "Validado" : "Rejeitado na validação",
                        resultado.aprovado() ? "O relatório não tem erros." : "A validação encontrou erros.");
            } else {
                Sistema s = sistemas.porId(numero(idDoSistema)).orElseThrow(() -> new ErroNegocio("O sistema não existe."));
                resultado = submissao.novaVersao(eu, tem(req, Permissao.SISTEMAS_GERIR), s, war, sql, parametro(req, "notas"));
                Auditar.registar(req, "NOVA_VERSAO", "Sistema " + s.getSlug());
                Eventos.registar(req, s.getId(), "Nova versão submetida",
                        resultado.aprovado() ? "Validada; à espera de aprovação." : "A validação encontrou erros.");
            }
            mensagem(req, resultado.aprovado() ? "ok" : "aviso", resultado.aprovado()
                    ? "Submissão recebida e validada. Aguarda a aprovação do administrador."
                    : "A validação encontrou erros. Vê o relatório abaixo e submete uma nova versão corrigida.");
            redireccionar(req, resp, "/autor/sistemas/" + resultado.sistemaId());
        } catch (ErroNegocio e) {
            req.setAttribute("erro", e.getMessage());
            req.setAttribute("valores", Map.of(
                    "slug", parametro(req, "slug"), "nome", parametro(req, "nome"),
                    "descricao", parametro(req, "descricao"), "categoria", parametro(req, "categoria"),
                    "tipo", parametro(req, "tipo"), "urlExterna", parametro(req, "urlExterna"),
                    "demoCredenciais", parametro(req, "demoCredenciais"), "autores", parametro(req, "autores")));
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mostrar(req, resp, "autor-submeter.jsp");
        } catch (IllegalStateException e) {
            // O contentor recusa ficheiros acima do limite antes de chegarem ao nosso código.
            req.setAttribute("erro", "O ficheiro é demasiado grande (máximo 50 MB para o .war).");
            resp.setStatus(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            mostrar(req, resp, "autor-submeter.jsp");
        }
    }

    private Pedido pedido(HttpServletRequest req) {
        String autores = parametro(req, "autores");
        return new Pedido(parametro(req, "slug").toLowerCase(), parametro(req, "nome"), parametro(req, "descricao"),
                parametro(req, "categoria"), "EXTERNO".equals(parametro(req, "tipo")) ? "EXTERNO" : "INTERNO",
                parametro(req, "urlExterna"), parametro(req, "demoCredenciais"), autores);
    }

    private Upload upload(HttpServletRequest req, String campo, String extensao) throws IOException, ServletException {
        Part parte = req.getPart(campo);
        if (parte == null || parte.getSize() == 0) {
            return null;
        }
        String nome = parte.getSubmittedFileName() == null ? "" : parte.getSubmittedFileName();
        if (!nome.toLowerCase().endsWith(extensao)) {
            throw new ErroNegocio("O ficheiro \"" + nome + "\" deve ter a extensão " + extensao + ".");
        }
        return new Upload(nome, parte.getSize(), parte.getInputStream());
    }
}
