package it.unicam.hackhub.messaggi;

import it.unicam.hackhub.Errore;
import it.unicam.hackhub.eventi.*;
import it.unicam.hackhub.utenti.RepositoryUtente;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static it.unicam.hackhub.Errore.Tipo.*;
import static it.unicam.hackhub.Errore.verifica;

@Service
public class MessaggioService {
    private final RepositoryHackathon eventi;
    private final RepositoryUtente utenti;
    private final IscrizioneService iscrizioni;
    private final MessaggioRepository messaggi;
    private final MessaggioFactory factory;
    private final MessaggioDispatcher dispatcher;
    private final TransactionTemplate transazione;

    public MessaggioService(RepositoryHackathon eventi, RepositoryUtente utenti, IscrizioneService iscrizioni,
                            MessaggioRepository messaggi, MessaggioFactory factory,
                            MessaggioDispatcher dispatcher, TransactionTemplate transazione) {
        this.eventi = eventi;
        this.utenti = utenti;
        this.iscrizioni = iscrizioni;
        this.messaggi = messaggi;
        this.factory = factory;
        this.dispatcher = dispatcher;
        this.transazione = transazione;
    }

    public record Richiesta(List<Long> destinatari, String contenuto) {}
    public record Esito(long id, List<Long> destinatari, MessaggioDispatcher.Esito notifiche) {}
    private enum Destinazione { TEAM, STAFF }

    public Esito inviaMessaggioTeam(long utente, long evento, Richiesta dati) {
        return invia(utente, evento, dati, Destinazione.TEAM);
    }

    public Esito inviaMessaggioStaff(long utente, long evento, Richiesta dati) {
        return invia(utente, evento, dati, Destinazione.STAFF);
    }

    private Esito invia(long utente, long evento, Richiesta dati, Destinazione destinazione) {
        // Il commit deve riuscire prima che parta qualsiasi avviso esterno.
        var salvato = transazione.execute(status -> {
            Hackathon h = eventi.perModifica(evento);
            if (destinazione == Destinazione.TEAM) h.richiedi(utente, TipoStaff.ORGANIZZATORE);
            else h.richiediStaff(utente);

            verifica(dati.destinatari() != null && !dati.destinatari().isEmpty()
                    && dati.destinatari().stream().allMatch(id -> id != null && id > 0),
                    DATI, "Indicare almeno un destinatario valido");
            var selezione = new LinkedHashSet<>(dati.destinatari());
            Set<Long> ids = destinazione == Destinazione.TEAM
                    ? membri(h, selezione) : colleghi(h, utente, selezione);
            var destinatari = ids.stream().map(utenti::trova).collect(Collectors.toCollection(LinkedHashSet::new));
            return messaggi.salva(factory.createMessaggio(utenti.trova(utente), h, destinatari, dati.contenuto()));
        });
        Objects.requireNonNull(salvato);
        return new Esito(salvato.id(), MessaggioMapper.toIdList(salvato), dispatcher.dispatch(salvato));
    }

    private Set<Long> membri(Hackathon h, Set<Long> selezione) {
        var ids = new LinkedHashSet<Long>();
        for (long team : selezione) ids.addAll(iscrizioni.teamIscritto(team, h.id()).utenti());
        return ids;
    }

    private Set<Long> colleghi(Hackathon h, long mittente, Set<Long> selezione) {
        selezione.remove(mittente);
        verifica(selezione.stream().allMatch(h::nelloStaff), DATI, "Destinatario esterno allo staff dell'evento");
        return selezione;
    }

    @Transactional(readOnly = true)
    public List<MessaggioMapper.Voce> getMessaggiRicevuti(long utente) {
        return messaggi.ricevuti(utente).stream().map(MessaggioMapper::voce).toList();
    }

    @Transactional(readOnly = true)
    public MessaggioMapper.Dettaglio dettaglio(long utente, long id) {
        var m = messaggi.ricevuto(utente, id)
                .orElseThrow(() -> new Errore(ASSENTE, "Messaggio non presente nella casella"));
        return new MessaggioMapper.Dettaglio(MessaggioMapper.voce(m), m.contenuto);
    }
}
