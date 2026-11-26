package ao.sos.hub.dao;

import ao.sos.hub.model.UserDTO;

import java.util.List;
import java.util.Optional;

/**
 * Contas de acesso à plataforma.
 *
 * Limitação conhecida: as contas estão em memória porque a base de dados ainda não está ligada
 * (RF02 pede BD). Só há hashes PBKDF2 aqui; as passwords em texto nunca entram no repositório.
 * Quando a BD estiver pronta, só este ficheiro muda: o serviço continua a pedir
 * {@link #procurarPorIdentificador(String)}.
 */
public class UtilizadorDAO {

    private static final List<UserDTO> CONTAS = List.of(
            new UserDTO(1L, "Adriano Tchiloya", "2024001", "adriano.tchiloya@isptec.co.ao",
                    "pbkdf2$120000$QwwmNdR5OzFRSgGNBd6I3Q==$BmTSvrIeRKi6qdoMPl3H3+J/vhd5Q/y8TtyryxJHH3c=",
                    "ADMIN", true),
            new UserDTO(2L, "Colega Biblioteca", "2024045", "biblioteca.autor@isptec.co.ao",
                    "pbkdf2$120000$HblXmWhdsTgiR1lGiAJ91w==$hbaanBperWg7kJn6XVj4rD9CTGfO7e8a5LCiydK2sjI=",
                    "AUTOR", true),
            new UserDTO(3L, "Colega Farmacia", "2024089", "farmacia.autor@isptec.co.ao",
                    "pbkdf2$120000$Gc7YqUkZNVT4TnmIFtlRBA==$epvmtGxozmbQlm9ORnH/N68FWbB4W6QOKsPvFei0Ob0=",
                    "AUTOR", false)
    );

    /** Procura por email (sem distinguir maiúsculas) ou por número de estudante. */
    public Optional<UserDTO> procurarPorIdentificador(String identificador) {
        return CONTAS.stream()
                .filter(c -> c.getEmail().equalsIgnoreCase(identificador)
                        || c.getNumeroEstudante().equals(identificador))
                .findFirst();
    }
}
