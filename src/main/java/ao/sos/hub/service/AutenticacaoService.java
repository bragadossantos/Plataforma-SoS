package ao.sos.hub.service;

import ao.sos.hub.dao.UserDAO;
import ao.sos.hub.model.UserDTO;
import ao.sos.hub.util.PasswordHasher;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class AutenticacaoService {

    public enum Estado { OK, CREDENCIAIS_INVALIDAS, CONTA_PENDENTE, CONTA_BLOQUEADA, BLOQUEADO }

    public record Resultado(Estado estado, UserDTO utilizador, long minutosEspera) {
    }

    private static final int MAX_FALHAS = 5;
    private static final long BLOQUEIO_MS = 5 * 60 * 1000L;
    private static final int MAX_REGISTOS = 10_000;

    // Hash de uma password qualquer: serve para gastar o mesmo tempo quando a conta não existe,
    // senão a resposta mais rápida revelava que o utilizador não existe.
    private static final String HASH_FALSO = PasswordHasher.gerarHash("sem-conta".toCharArray());

    private final Function<String, Optional<UserDTO>> fonteContas;
    // identificador -> {falhas seguidas, instante em que o bloqueio termina}
    private final Map<String, long[]> falhas = new ConcurrentHashMap<>();

    public AutenticacaoService() {
        this(new UserDAO()::procurarPorIdentificador);
    }

    public AutenticacaoService(Function<String, Optional<UserDTO>> fonteContas) {
        this.fonteContas = fonteContas;
    }

    public Resultado autenticar(String identificador, char[] password) {
        String chave = identificador.toLowerCase();

        long espera = msAteDesbloqueio(chave);
        if (espera > 0) {
            return new Resultado(Estado.BLOQUEADO, null, (espera + 59_999) / 60_000);
        }

        Optional<UserDTO> conta = fonteContas.apply(identificador);
        String hash = conta.map(UserDTO::getSenha).orElse(HASH_FALSO);
        boolean passwordCerta = PasswordHasher.verificar(password, hash);

        if (conta.isEmpty() || !passwordCerta) {
            registarFalha(chave);
            return new Resultado(Estado.CREDENCIAIS_INVALIDAS, null, 0);
        }

        falhas.remove(chave);
        UserDTO c = conta.get();
        // O estado da conta só é revelado a quem sabe a password; não dá para descobrir contas à sorte.
        return switch (c.getEstado()) {
            case UserDTO.ESTADO_ACTIVO -> new Resultado(Estado.OK, c.semSenha(), 0);
            case UserDTO.ESTADO_BLOQUEADO -> new Resultado(Estado.CONTA_BLOQUEADA, null, 0);
            default -> new Resultado(Estado.CONTA_PENDENTE, null, 0);
        };
    }

    private long msAteDesbloqueio(String chave) {
        long[] registo = falhas.get(chave);
        return registo == null ? 0 : registo[1] - System.currentTimeMillis();
    }

    private void registarFalha(String chave) {
        if (falhas.size() > MAX_REGISTOS) {
            falhas.clear();
        }
        falhas.compute(chave, (k, registo) -> {
            long agora = System.currentTimeMillis();
            long total = (registo == null || registo[1] != 0 && registo[1] < agora) ? 1 : registo[0] + 1;
            return total >= MAX_FALHAS ? new long[]{0, agora + BLOQUEIO_MS} : new long[]{total, 0};
        });
    }
}
