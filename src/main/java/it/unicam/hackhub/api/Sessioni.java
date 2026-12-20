package it.unicam.hackhub.api;

import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
class Sessioni {
    private record Sessione(long utente, Instant scadenza) {}
    private final Map<String, Sessione> sessioni = new ConcurrentHashMap<>();

    String apri(long id) {
        Instant ora = Instant.now();
        sessioni.values().removeIf(s -> !ora.isBefore(s.scadenza()));
        String token = UUID.randomUUID().toString();
        sessioni.put(token, new Sessione(id, ora.plusSeconds(8 * 3600)));
        return token;
    }

    Long utente(String header) {
        if (header == null || !header.startsWith("Bearer ")) return null;
        Sessione s = sessioni.get(header.substring(7));
        return s != null && Instant.now().isBefore(s.scadenza()) ? s.utente() : null;
    }

    void chiudi(String header) { sessioni.remove(header.substring(7)); }
}
