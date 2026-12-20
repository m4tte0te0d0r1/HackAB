package it.unicam.hackhub.messaggi;

import it.unicam.hackhub.eventi.Hackathon;
import it.unicam.hackhub.utenti.Utente;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.util.Set;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.DATI;

@Component
class MessaggioFactory {
    private final Clock clock;

    MessaggioFactory(Clock clock) { this.clock = clock; }

    Messaggio createMessaggio(Utente mittente, Hackathon evento, Set<Utente> destinatari, String contenuto) {
        verifica(!destinatari.isEmpty(), DATI, "Nessun destinatario valido");
        return new Messaggio(mittente, evento, destinatari, testo(contenuto, 2000), clock.instant());
    }
}
