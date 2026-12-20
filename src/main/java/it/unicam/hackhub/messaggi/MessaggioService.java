package it.unicam.hackhub.messaggi;

import it.unicam.hackhub.Errore;
import it.unicam.hackhub.eventi.*;
import it.unicam.hackhub.utenti.RepositoryUtente;
import it.unicam.hackhub.team.Team;
import it.unicam.hackhub.team.TeamService;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.time.Clock;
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
    private final Clock clock;
    private final TeamService teams;
    private final RepositoryHackathon eventi;
    private final RepositoryUtente utenti;
    private final IscrizioneService iscrizioni;
    private final MessaggioRepository messaggi;
    private final MessaggioFactory factory;
    private final MessaggioDispatcher dispatcher;
    private final TransactionTemplate transazione;

    public MessaggioService(RepositoryHackathon eventi, RepositoryUtente utenti, IscrizioneService iscrizioni,
                            MessaggioRepository messaggi, MessaggioFactory factory,
                            MessaggioDispatcher dispatcher, TransactionTemplate transazione,
                            TeamService teams, Clock clock) {
        this.teams = teams;
        this.clock = clock;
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
        return notifica(salvato);
    }

    private Esito notifica(Messaggio salvato) {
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

    public record Supporto(String oggetto, String contenuto) {
        public Supporto {
            verifica(oggetto != null && !oggetto.isBlank(), DATI, "Inserire l'oggetto");
            verifica(contenuto != null && !contenuto.isBlank(), DATI, "Descrivere il problema");
            oggetto = Errore.testo(oggetto, 150);
            contenuto = Errore.testo(contenuto, 2000);
        }
    }

    public record Modulo(long teamId, String nomeTeam, String evento) {}

    private void richiediInCorso(Hackathon h) {
        verifica(h.stato(clock.instant()) == StatoHackathon.IN_CORSO, CONFLITTO,
                "Supporto disponibile solo durante la gara");
    }

    private Team richiedente(Hackathon h, long utente) {
        richiediInCorso(h);
        return iscrizioni.teamIscritto(teams.di(utente, false).id(), h.id());
    }

    @Transactional(readOnly = true)
    public Modulo preparaRichiestaSupporto(long utente, long evento) {
        var h = eventi.trova(evento);
        var team = richiedente(h, utente);
        return new Modulo(team.id(), team.nome(), h.nome());
    }

    public static class InvioFallito extends RuntimeException {
        public final Supporto bozza;

        InvioFallito(Supporto bozza, RuntimeException causa) {
            super("Richiesta non consegnata, riprovare", causa);
            this.bozza = bozza;
        }
    }

    public Esito inviaRichiestaSupporto(long utente, long evento, Supporto dati) {
        Messaggio salvato;
        try {
            salvato = transazione.execute(status -> {
                var h = eventi.perModifica(evento);
                var team = richiedente(h, utente);
                var richiesta = factory.richiestaSupporto(utenti.trova(utente), h, team, dati);
                avvisaSeFallisce(h);
                return messaggi.salva(richiesta);
            });
        } catch (DataAccessException | TransactionException errore) {
            throw new InvioFallito(dati, errore);
        }
        return notifica(salvato);
    }

    private void avvisaSeFallisce(Hackathon h) {
        var organizzatore = h.incaricati(TipoStaff.ORGANIZZATORE).getFirst();
        String evento = h.nome();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int stato) {
                if (stato == STATUS_ROLLED_BACK) dispatcher.disservizio(evento, organizzatore);
            }
        });
    }

    private void richiediMentore(long utente, long evento) {
        var h = eventi.trova(evento);
        h.richiedi(utente, TipoStaff.MENTORE);
        richiediInCorso(h);
    }

    @Transactional(readOnly = true)
    public List<MessaggioMapper.Richiesta> getRichiesteSupporto(long utente, long evento) {
        richiediMentore(utente, evento);
        return messaggi.richieste(utente, evento, null).stream().map(MessaggioMapper::richiesta).toList();
    }

    @Transactional(readOnly = true)
    public MessaggioMapper.DettaglioSupporto richiesta(long utente, long evento, long id) {
        richiediMentore(utente, evento);
        var m = messaggi.richieste(utente, evento, id).stream().findFirst()
                .orElseThrow(() -> new Errore(ASSENTE, "Richiesta non presente nella casella"));
        return new MessaggioMapper.DettaglioSupporto(MessaggioMapper.richiesta(m), m.mittente.profilo(), m.contenuto);
    }

}
