package ao.sos.hub.util;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Configuração local. Ordem de prioridade: variável de ambiente SOS_<CHAVE> (db.url vira SOS_DB_URL),
 * depois o ficheiro indicado em SOS_CONFIG, depois ~/.sos/sos.properties. O ficheiro não vai para o Git.
 */
public final class Config {

    private static final Properties FICHEIRO = carregar();

    private Config() {
    }

    private static Properties carregar() {
        Properties propriedades = new Properties();
        String indicado = System.getenv("SOS_CONFIG");
        Path ficheiro = indicado != null && !indicado.isBlank()
                ? Path.of(indicado)
                : Path.of(System.getProperty("user.home"), ".sos", "sos.properties");
        if (Files.isReadable(ficheiro)) {
            try (Reader leitor = Files.newBufferedReader(ficheiro, StandardCharsets.UTF_8)) {
                propriedades.load(leitor);
            } catch (IOException e) {
                throw new ErroPlataforma("Não foi possível ler a configuração " + ficheiro, e);
            }
        }
        return propriedades;
    }

    public static String obter(String chave, String omissao) {
        String ambiente = System.getenv("SOS_" + chave.toUpperCase().replace('.', '_'));
        if (ambiente != null && !ambiente.isBlank()) {
            return ambiente.trim();
        }
        String valor = FICHEIRO.getProperty(chave);
        return valor != null && !valor.isBlank() ? valor.trim() : omissao;
    }

    public static int inteiro(String chave, int omissao) {
        try {
            return Integer.parseInt(obter(chave, String.valueOf(omissao)));
        } catch (NumberFormatException e) {
            return omissao;
        }
    }
}
