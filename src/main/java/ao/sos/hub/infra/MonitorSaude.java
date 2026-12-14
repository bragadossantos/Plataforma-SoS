package ao.sos.hub.infra;

import ao.sos.hub.dao.SistemaDAO;
import ao.sos.hub.model.Sistema;
import ao.sos.hub.service.Eventos;
import ao.sos.hub.util.Config;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Health check periódico (RF30): de minuto a minuto pede /<slug>/health (ou a página inicial) a cada
 * sistema activo e guarda No ar, Lento ou Em baixo. A thread pára quando a aplicação é desligada.
 */
public final class MonitorSaude {

    private static final Logger LOG = Logger.getLogger(MonitorSaude.class.getName());
    private static final int LIMITE_LENTO_MS = 2000;

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3)).followRedirects(Redirect.NORMAL).build();
    private static final SistemaDAO SISTEMAS = new SistemaDAO();
    private static ScheduledExecutorService agendador;

    private MonitorSaude() {
    }

    public static synchronized void iniciar() {
        if (agendador != null) {
            return;
        }
        agendador = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread fio = new Thread(r, "sos-monitor-saude");
            fio.setDaemon(true);
            return fio;
        });
        int intervalo = Math.max(10, Config.inteiro("monitor.intervalo", 60));
        agendador.scheduleWithFixedDelay(MonitorSaude::ciclo, 20, intervalo, TimeUnit.SECONDS);
    }

    public static synchronized void parar() {
        if (agendador != null) {
            agendador.shutdownNow();
            agendador = null;
        }
    }

    private static void ciclo() {
        try {
            List<Sistema> activos = SISTEMAS.activos();
            for (Sistema s : activos) {
                verificar(s);
            }
        } catch (RuntimeException e) {
            // Um ciclo falhado (ex.: BD em baixo) não pode matar o agendador: tenta outra vez no próximo.
            LOG.log(Level.WARNING, "Ciclo de monitorização falhou: " + e.getMessage());
        }
    }

    /** Verifica já um sistema (usado também logo a seguir a um deploy). */
    public static void verificar(Sistema s) {
        String base = s.isExterno() ? s.getUrlExterna() : Config.obter("tomcat.url", "http://localhost:8080") + "/" + s.getSlug();
        int[] resultado = s.isExterno() ? pedir(base) : pedirComRecuo(base);
        int http = resultado[0];
        int ms = resultado[1];
        String estado = http >= 200 && http < 400 ? (ms > LIMITE_LENTO_MS ? "LENTO" : "NO_AR") : "EM_BAIXO";
        Integer latencia = http == 0 ? null : ms;
        SISTEMAS.registarSaude(s.getId(), estado, latencia);
        if (!estado.equals(s.getSaude())) {
            // Só as mudanças ficam no histórico do processo; senão haveria um evento por minuto.
            Eventos.registar(s.getId(), "Monitor", "Estado de saúde: " + textoSaude(estado),
                    latencia == null ? "Sem resposta." : latencia + " ms.");
        }
        SISTEMAS.registarVerificacao(s.getId(), estado, latencia, http == 0 ? null : http);
    }

    private static String textoSaude(String estado) {
        return switch (estado) {
            case "NO_AR" -> "No ar";
            case "LENTO" -> "Lento";
            default -> "Em baixo";
        };
    }

    /** Tenta /health e, se o sistema não o tiver (404), a página inicial. */
    private static int[] pedirComRecuo(String base) {
        int[] saude = pedir(base + "/health");
        return saude[0] == 404 ? pedir(base + "/") : saude;
    }

    /** Devolve {código HTTP (0 = sem resposta), milissegundos}. */
    private static int[] pedir(String url) {
        long inicio = System.nanoTime();
        try {
            HttpRequest pedido = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(5)).GET().build();
            HttpResponse<Void> resposta = HTTP.send(pedido, BodyHandlers.discarding());
            return new int[] {resposta.statusCode(), (int) ((System.nanoTime() - inicio) / 1_000_000)};
        } catch (java.io.IOException | IllegalArgumentException e) {
            return new int[] {0, (int) ((System.nanoTime() - inicio) / 1_000_000)};
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new int[] {0, 0};
        }
    }
}
