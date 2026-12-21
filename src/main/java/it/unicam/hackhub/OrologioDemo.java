package it.unicam.hackhub;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

public class OrologioDemo extends Clock {
    private volatile Instant ora;

    public OrologioDemo(Instant ora) {
        // La demo avanza a secondi interi. Evita arrotondamenti delle scadenze in H2.
        this.ora = ora.truncatedTo(ChronoUnit.MILLIS);
    }

    public synchronized void avanza(long secondi) {
        Errore.verifica(secondi > 0 && secondi <= 31536000, Errore.Tipo.DATI, "Intervallo non valido");
        ora = ora.plusSeconds(secondi);
    }

    @Override public ZoneId getZone() { return ZoneOffset.UTC; }
    @Override public Clock withZone(ZoneId zone) { return fixed(ora, zone); }
    @Override public Instant instant() { return ora; }
}
