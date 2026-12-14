package ao.sos.hub.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash de passwords com PBKDF2 (já vem no JDK, não precisa de bibliotecas).
 * Formato guardado: pbkdf2$iteracoes$sal$hash (sal e hash em Base64).
 */
public final class PasswordHasher {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACOES = 120_000;
    private static final int BYTES_SAL = 16;
    private static final int BITS_HASH = 256;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private PasswordHasher() {
    }

    public static String gerarHash(char[] password) {
        byte[] sal = new byte[BYTES_SAL];
        ALEATORIO.nextBytes(sal);
        byte[] hash = calcular(password, sal, ITERACOES);
        Base64.Encoder base64 = Base64.getEncoder();
        return "pbkdf2$" + ITERACOES + "$" + base64.encodeToString(sal) + "$" + base64.encodeToString(hash);
    }

    public static boolean verificar(char[] password, String guardado) {
        String[] partes = guardado.split("[$]");
        if (partes.length != 4 || !"pbkdf2".equals(partes[0])) {
            return false;
        }
        Base64.Decoder base64 = Base64.getDecoder();
        byte[] esperado = base64.decode(partes[3]);
        byte[] obtido = calcular(password, base64.decode(partes[2]), Integer.parseInt(partes[1]));
        // isEqual compara em tempo constante, para não revelar quantos bytes coincidem.
        return MessageDigest.isEqual(esperado, obtido);
    }

    private static byte[] calcular(char[] password, byte[] sal, int iteracoes) {
        try {
            PBEKeySpec especificacao = new PBEKeySpec(password, sal, iteracoes, BITS_HASH);
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(especificacao).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 indisponível neste JDK", e);
        }
    }
}
