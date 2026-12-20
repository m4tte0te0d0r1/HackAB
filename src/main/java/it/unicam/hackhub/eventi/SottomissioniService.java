package it.unicam.hackhub.eventi;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import it.unicam.hackhub.Errore;
import it.unicam.hackhub.team.TeamService;
import java.time.Clock;
import java.util.List;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.*;

@Service
@Transactional
public class SottomissioniService {
    private final RepositoryHackathon eventi;
    private final IscrizioneService iscrizioni;
    private final TeamService teams;
    private final RepositorySottomissione consegne;
    private final Clock clock;
    private final List<SottomissioneValidator> validatori = List.of(new LinkValidator(), new FileValidator());

    public SottomissioniService(RepositoryHackathon eventi, IscrizioneService iscrizioni, TeamService teams,
                                RepositorySottomissione consegne, Clock clock) {
        this.eventi = eventi;
        this.iscrizioni = iscrizioni;
        this.teams = teams;
        this.consegne = consegne;
        this.clock = clock;
    }

    public List<TipoFormato> formati() {
        return java.util.Arrays.stream(TipoFormato.values())
                .filter(formato -> validatori.stream().anyMatch(v -> v.supports(formato))).toList();
    }

    public Sottomissione.Vista invia(long utente, long evento, Sottomissione.Dati dati) {
        var h = eventi.perModifica(evento);
        var ora = clock.instant();
        verifica(h.stato(ora) == StatoHackathon.IN_CORSO && ora.isBefore(h.fine()), CONFLITTO, "Consegne chiuse");
        var i = iscrizioni.attiva(teams.di(utente, false).id(), evento);
        validatori.stream().filter(v -> v.supports(dati.formato())).findFirst()
                .orElseThrow(() -> new Errore(DATI, "Formato richiesto")).validate(dati);
        var s = consegne.per(i).orElseGet(() -> new Sottomissione(i));
        s.aggiorna(dati, ora);
        if (s.id() == null) consegne.salva(s);
        return s.vista();
    }

    public Sottomissione.Vista propria(long utente, long evento) {
        var i = iscrizioni.attiva(teams.di(utente, false).id(), evento);
        return consegne.per(i).orElseThrow(() -> new Errore(ASSENTE, "Nessuna consegna")).vista();
    }
}
