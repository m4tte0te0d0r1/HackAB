package it.unicam.hackhub;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

public class OrologioDemo extends Clock {
    private volatile Instant ora;

    public OrologioDemo(Instant ora) { this.ora = ora; }

    public synchronized void avanza(long secondi) {
        Errore.verifica(secondi > 0 && secondi <= 31536000, Errore.Tipo.DATI, "Intervallo non valido");
        ora = ora.plusSeconds(secondi);
    }

    @Override public ZoneId getZone() { return ZoneOffset.UTC; }
    @Override public Clock withZone(ZoneId zone) { return fixed(ora, zone); }
    @Override public Instant instant() { return ora; }
}
