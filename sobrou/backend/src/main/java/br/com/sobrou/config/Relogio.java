package br.com.sobrou.config;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Um lugar só para saber que dia é hoje (no fuso do Brasil). */
@Component
public class Relogio {
    private final Clock clock = Clock.system(ZoneId.of("America/Sao_Paulo"));
    private final LocalDate fixo;

    public Relogio(@Value("${sobrou.hoje:}") String hoje) {
        this.fixo = hoje.isBlank() ? null : LocalDate.parse(hoje);
    }

    public LocalDate hoje() {
        return fixo != null ? fixo : LocalDate.now(clock);
    }
}
