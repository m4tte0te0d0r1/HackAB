package it.unicam.hackhub.eventi;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import it.unicam.hackhub.Errore;
import it.unicam.hackhub.team.*;
import java.time.Clock;
import java.util.List;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.*;
import static it.unicam.hackhub.eventi.StatoIscrizione.*;

@Service
@Transactional
public class IscrizioneService {
    private final RepositoryHackathon eventi;
    private final RepositoryIscrizione iscrizioni;
    private final TeamService teams;
    private final RepositoryTeam gruppi;
    private final Clock clock;

    public IscrizioneService(RepositoryHackathon eventi, RepositoryIscrizione iscrizioni,
                             TeamService teams, RepositoryTeam gruppi, Clock clock) {
        this.eventi = eventi;
        this.iscrizioni = iscrizioni;
        this.teams = teams;
        this.gruppi = gruppi;
        this.clock = clock;
    }

    public Iscrizione.Vista iscrivi(long utente, long evento) {
        Hackathon h = eventi.perModifica(evento);
        Team team = gruppi.perModifica(teams.di(utente, true).id());
        verifica(h.aperto(clock.instant()), CONFLITTO, "Iscrizioni chiuse");
        verifica(team.utenti().size() <= h.capienza(), CONFLITTO, "Troppi membri");
        verifica(team.utenti().stream().noneMatch(h::nelloStaff), CONFLITTO, "Membro nello staff");
        verifica(iscrizioni.attive(team).stream().noneMatch(i -> h.sovrapposto(i.evento)),
                CONFLITTO, "Il team è già iscritto a un evento nello stesso periodo");
        var precedente = iscrizioni.cerca(team.id(), evento);
        if (precedente.isPresent()) {
            Iscrizione i = precedente.get();
            verifica(i.stato == DISISCRITTO, CONFLITTO, "Iscrizione non consentita");
            i.iscrivi(clock.instant());
            return i.vista();
        }
        return iscrizioni.salva(new Iscrizione(team, h, clock.instant())).vista();
    }

    public Iscrizione.Vista disiscrivi(long utente, long evento) {
        Hackathon h = eventi.perModifica(evento);
        Team team = teams.di(utente, true);
        verifica(h.aperto(clock.instant()), CONFLITTO, "Iscrizioni chiuse");
        Iscrizione i = attiva(team.id(), evento);
        i.stato = DISISCRITTO;
        i.dataDisiscrizione = clock.instant();
        return i.vista();
    }

    public List<Team.Vista> getTeamIscritti(long utente, long evento) {
        var h = eventi.trova(evento);
        h.richiediStaff(utente);
        return iscrizioni.partecipanti(h).stream().map(i -> i.team.vista()).toList();
    }

    public Team.Vista partecipante(long utente, long evento, long team) {
        eventi.trova(evento).richiediStaff(utente);
        return attiva(team, evento).team.vista();
    }

    public Team teamIscritto(long team, long evento) {
        return attiva(team, evento).team;
    }

    Iscrizione attiva(long team, long evento) {
        return iscrizioni.cerca(team, evento).filter(i -> i.stato == ISCRITTO)
                .orElseThrow(() -> new Errore(VIETATO, "Team non iscritto o squalificato"));
    }
}
