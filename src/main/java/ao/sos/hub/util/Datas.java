package ao.sos.hub.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Datas {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Datas() {
    }

    public static String formatar(LocalDateTime data) {
        return data == null ? "—" : data.format(FORMATO);
    }
}
