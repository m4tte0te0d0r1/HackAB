package it.unicam.hackhub.eventi;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import it.unicam.hackhub.utenti.RepositoryUtente;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.*;

@Service
@Transactional
public class HackathonService {
    private final RepositoryHackathon eventi;
    private final RepositoryUtente utenti;
    private final Clock clock;
    private final ProclamazioneService proclamazione;

    public HackathonService(RepositoryHackathon eventi, RepositoryUtente utenti, Clock clock,
                            ProclamazioneService proclamazione) {
        this.eventi = eventi;
        this.utenti = utenti;
        this.clock = clock;
        this.proclamazione = proclamazione;
    }

    public List<Hackathon.Vista> aperti() {
        Instant ora = clock.instant();
        return eventi.aperti(ora).stream().map(h -> h.vista(ora)).toList();
    }

    public List<Hackathon.Vista> getEventiByStato(StatoHackathon stato) {
        Instant ora = clock.instant();
        return eventi.catalogo().stream().filter(h -> h.stato(ora) == stato).map(h -> h.vista(ora)).toList();
    }

    public Hackathon.Vista dettaglio(long id) {
        return eventi.trova(id).vista(clock.instant());
    }

    public Hackathon.Vista crea(long organizzatore, HackathonBuilder.Dati dati) {
        Instant ora = clock.instant();
        var builder = new HackathonBuilder().datiEvento(dati, ora);
        verifica(!eventi.esisteNome(dati.nome().strip()), CONFLITTO, "Nome evento occupato");
        verifica(dati.mentori() != null && dati.mentori().stream().noneMatch(java.util.Objects::isNull),
                DATI, "Elenco mentori non valido");
        var evento = builder.staff(utenti.trova(organizzatore), utenti.trova(dati.giudiceId()),
                dati.mentori().stream().map(utenti::trova).toList()).build();
        return eventi.salva(evento).vista(ora);
    }

    public ProclamazioneService.Classifica classifica(long utente, long evento) {
        var h = eventi.trova(evento);
        h.richiedi(utente, TipoStaff.ORGANIZZATORE);
        var stato = h.stato(clock.instant());
        verifica(stato == StatoHackathon.IN_VALUTAZIONE || stato == StatoHackathon.CONCLUSO,
                CONFLITTO, "Classifica non ancora disponibile");
        return proclamazione.classifica(h);
    }

    public ProclamazioneService.Classifica proclamaTeamVincitore(long utente, long evento,
                                                                ProclamazioneService.Classifica anteprima) {
        var h = eventi.perModifica(evento);
        h.richiedi(utente, TipoStaff.ORGANIZZATORE);
        verifica(h.stato(clock.instant()) == StatoHackathon.IN_VALUTAZIONE,
                CONFLITTO, "Proclamazione consentita solo in valutazione");
        return proclamazione.conferma(h, anteprima);
    }

}
