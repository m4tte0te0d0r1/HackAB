package it.unicam.hackhub.messaggi;

import it.unicam.hackhub.utenti.Utente;
import java.time.Instant;
import java.util.List;

public final class MessaggioMapper {
    private MessaggioMapper() {}

    public record Voce(long id, long eventoId, String evento, Utente.Profilo mittente, Instant dataInvio) {}
    public record Dettaglio(Voce messaggio, String contenuto) {}

    static Voce voce(Messaggio m) {
        return new Voce(m.id(), m.hackathon.id(), m.hackathon.nome(), m.mittente.profilo(), m.dataInvio);
    }

    static List<Long> toIdList(Messaggio m) {
        return m.destinatari.stream().map(Utente::id).sorted().toList();
    }

    public record Richiesta(long id, long teamId, String nomeTeam, String oggetto, Instant dataInvio, String stato) {}
    public record DettaglioSupporto(Richiesta richiesta, Utente.Profilo mittente, String contenuto) {}

    static Richiesta richiesta(Messaggio m) {
        return new Richiesta(m.id(), m.teamRichiedente.id(), m.teamRichiedente.nome(),
                m.oggetto, m.dataInvio, m.statoRichiesta);
    }

}
