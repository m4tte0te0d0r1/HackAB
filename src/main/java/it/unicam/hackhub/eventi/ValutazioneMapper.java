package it.unicam.hackhub.eventi;

import java.time.Instant;

public final class ValutazioneMapper {
    private ValutazioneMapper() {}

    public record Vista(int voto, String commento, Instant dataValutazione) {}

    static Vista vista(Valutazione v) {
        return new Vista(v.voto, v.commento, v.dataValutazione);
    }
}
