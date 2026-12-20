package it.unicam.hackhub.eventi;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import it.unicam.hackhub.utenti.RepositoryUtente;
import it.unicam.hackhub.utenti.Utente;
import java.time.Clock;
import java.util.List;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.*;
import static it.unicam.hackhub.eventi.TipoStaff.*;

@Service
@Transactional
public class StaffService {
    private final RepositoryHackathon eventi;
    private final RepositoryIscrizione iscrizioni;
    private final RepositoryUtente utenti;
    private final Clock clock;

    public StaffService(RepositoryHackathon eventi, RepositoryIscrizione iscrizioni, RepositoryUtente utenti, Clock clock) {
        this.eventi = eventi;
        this.iscrizioni = iscrizioni;
        this.utenti = utenti;
        this.clock = clock;
    }

    public record Collega(Utente.Profilo utente, TipoStaff ruolo) {}

    public List<Collega> colleghi(long utente, long evento) {
        var h = eventi.trova(evento);
        h.richiediStaff(utente);
        return h.staff.stream().filter(r -> r.utente.id() != utente)
                .map(r -> new Collega(r.utente.profilo(), r.tipo)).toList();
    }

    public List<Utente.Profilo> candidati(long utente, long evento) {
        Hackathon h = eventi.trova(evento);
        h.richiedi(utente, ORGANIZZATORE);
        var esclusi = iscrizioni.partecipanti(h).stream().flatMap(i -> i.team.utenti().stream()).toList();
        return utenti.elenco(false).stream().filter(u -> !h.nelloStaff(u.id()) && !esclusi.contains(u.id()))
                .map(Utente::profilo).toList();
    }

    public void aggiungiMentori(long utente, long evento, List<Long> ids) {
        Hackathon h = eventi.perModifica(evento);
        var disponibili = candidati(utente, evento).stream().map(Utente.Profilo::id).toList();
        verifica(clock.instant().isBefore(h.fine()), CONFLITTO, "Evento terminato");
        verifica(ids != null && !ids.isEmpty() && ids.stream().distinct().count() == ids.size()
                && disponibili.containsAll(ids), DATI, "Mentori non disponibili o duplicati");
        ids.forEach(id -> h.staff.add(new Ruolo(utenti.trova(id), MENTORE)));
    }
}
