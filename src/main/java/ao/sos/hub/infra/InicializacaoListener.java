package ao.sos.hub.infra;

import ao.sos.hub.util.Config;
import ao.sos.hub.util.ErroPlataforma;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Arranque e paragem da plataforma: prepara a BD, a pasta de uploads e a monitorização. */
@WebListener
public class InicializacaoListener implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(InicializacaoListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        // Muda a cada arranque: os navegadores deixam de usar o CSS/JS antigo guardado em cache.
        evento.getServletContext().setAttribute("versaoRecursos", String.valueOf(System.currentTimeMillis()));
        try {
            Esquema.iniciar();
            Files.createDirectories(pastaUploads());
            LOG.info("Plataforma SoS pronta. Uploads em " + pastaUploads());
        } catch (ErroPlataforma | IOException e) {
            // A plataforma arranca na mesma: as páginas mostram a mensagem em vez de o Tomcat falhar o deploy.
            LOG.log(Level.SEVERE, "Arranque incompleto: " + e.getMessage(), e);
            evento.getServletContext().setAttribute("arranqueErro", e.getMessage());
        }
        MonitorSaude.iniciar();
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        MonitorSaude.parar();
    }

    public static Path pastaUploads() {
        return Path.of(Config.obter("uploads.dir", Path.of(System.getProperty("user.home"), ".sos", "uploads").toString()));
    }
}
