package it.unicam.hackhub.messaggi;

import it.unicam.hackhub.eventi.Hackathon;
import it.unicam.hackhub.utenti.Utente;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.util.Set;
import java.util.LinkedHashSet;
import it.unicam.hackhub.team.Team;
import it.unicam.hackhub.eventi.TipoStaff;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.*;

@Component
class MessaggioFactory {
    private final Clock clock;

    MessaggioFactory(Clock clock) { this.clock = clock; }

    Messaggio createMessaggio(Utente mittente, Hackathon evento, Set<Utente> destinatari, String contenuto) {
        verifica(!destinatari.isEmpty(), DATI, "Nessun destinatario valido");
        return new Messaggio(mittente, evento, destinatari, testo(contenuto, 2000), clock.instant());
    }

    Messaggio richiestaSupporto(Utente mittente, Hackathon evento, Team team, MessaggioService.Supporto dati) {
        var mentori = new LinkedHashSet<>(evento.incaricati(TipoStaff.MENTORE));
        verifica(!mentori.isEmpty(), CONFLITTO, "Nessun mentore assegnato all'evento");
        var richiesta = createMessaggio(mittente, evento, mentori, dati.contenuto());
        richiesta.categoriaMessaggio = CategoriaMessaggio.RICHIESTA_SUPPORTO;
        richiesta.statoRichiesta = "APERTA";
        richiesta.oggetto = dati.oggetto();
        richiesta.teamRichiedente = team;
        return richiesta;
    }

}
