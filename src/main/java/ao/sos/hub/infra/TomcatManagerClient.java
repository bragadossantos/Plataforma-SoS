package ao.sos.hub.infra;

import ao.sos.hub.util.Config;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;

/**
 * Cliente da API de texto do Tomcat Manager (/manager/text/*). Precisa de um utilizador com o papel
 * manager-script; as credenciais vêm da configuração (tomcat.manager.user / tomcat.manager.password).
 */
public class TomcatManagerClient {

    public record Resposta(boolean ok, String texto) {
    }

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    private String base() {
        return Config.obter("tomcat.url", "http://localhost:8080");
    }

    private String autorizacao() {
        String credenciais = Config.obter("tomcat.manager.user", "sos-deployer") + ":"
                + Config.obter("tomcat.manager.password", "");
        return "Basic " + Base64.getEncoder().encodeToString(credenciais.getBytes(StandardCharsets.UTF_8));
    }

    /** Instala (ou actualiza, se já existir) o .war no contexto /slug. */
    public Resposta deploy(String slug, Path war) {
        exigirSlug(slug);
        try {
            HttpRequest pedido = construir("/manager/text/deploy?path=/" + slug + "&update=true", Duration.ofMinutes(3))
                    .PUT(BodyPublishers.ofFile(war)).build();
            return enviar(pedido);
        } catch (FileNotFoundException e) {
            return new Resposta(false, "O ficheiro " + war + " já não existe no servidor.");
        }
    }

    public Resposta parar(String slug) {
        return accao("stop", slug);
    }

    public Resposta iniciar(String slug) {
        return accao("start", slug);
    }

    public Resposta recarregar(String slug) {
        return accao("reload", slug);
    }

    public Resposta remover(String slug) {
        return accao("undeploy", slug);
    }

    public Resposta listar() {
        return enviar(construir("/manager/text/list", Duration.ofSeconds(15)).GET().build());
    }

    private Resposta accao(String accao, String slug) {
        exigirSlug(slug);
        return enviar(construir("/manager/text/" + accao + "?path=/" + slug, Duration.ofMinutes(1)).GET().build());
    }

    private HttpRequest.Builder construir(String caminho, Duration limite) {
        return HttpRequest.newBuilder(URI.create(base() + caminho)).timeout(limite).header("Authorization", autorizacao());
    }

    private Resposta enviar(HttpRequest pedido) {
        try {
            HttpResponse<String> resposta = http.send(pedido, BodyHandlers.ofString(StandardCharsets.UTF_8));
            String texto = resposta.body() == null ? "" : resposta.body().trim();
            if (resposta.statusCode() == 401 || resposta.statusCode() == 403) {
                return new Resposta(false, "O Tomcat Manager recusou as credenciais (HTTP " + resposta.statusCode()
                        + "). Verificar tomcat.manager.user/password e o papel manager-script.");
            }
            return new Resposta(texto.startsWith("OK"), texto.isEmpty() ? "HTTP " + resposta.statusCode() : texto);
        } catch (IOException e) {
            return new Resposta(false, "Não foi possível contactar o Tomcat Manager em " + base() + ": " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new Resposta(false, "Pedido ao Tomcat Manager interrompido.");
        }
    }

    /** Última barreira: nunca tocar no ROOT (a própria plataforma) nem em contextos reservados. */
    private static void exigirSlug(String slug) {
        if (!ValidadorWar.slugValido(slug)) {
            throw new IllegalArgumentException("Slug não permitido: " + slug);
        }
    }
}
