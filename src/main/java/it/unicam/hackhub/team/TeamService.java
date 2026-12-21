package it.unicam.hackhub.team;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import it.unicam.hackhub.Errore;
import it.unicam.hackhub.eventi.RepositoryIscrizione;
import it.unicam.hackhub.eventi.StatoHackathon;
import it.unicam.hackhub.utenti.RepositoryUtente;
import it.unicam.hackhub.utenti.Utente;
import java.time.Clock;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.*;

@Service
@Transactional
public class TeamService {
    private final RepositoryTeam team;
    private final RepositoryUtente utenti;

    private final RepositoryIscrizione iscrizioni;
    private final Clock clock;

    public TeamService(RepositoryTeam team, RepositoryUtente utenti, RepositoryIscrizione iscrizioni, Clock clock) {
        this.iscrizioni = iscrizioni;
        this.clock = clock;
        this.team = team;
        this.utenti = utenti;
    }

    public Team.Vista crea(long utente, String nome) {
        Utente fondatore = libero(utente);
        verifica(!team.esisteNome(testo(nome, 80)), CONFLITTO, "Nome team occupato");
        return team.salva(new Team(nome, fondatore)).vista();
    }

    void unisci(Team gruppo, long utente) {
        team.perModifica(gruppo.id());
        Utente nuovo = libero(utente);
        var ora = clock.instant();
        for (var i : iscrizioni.attive(gruppo)) {
            var h = i.evento();
            if (h.stato(ora) == StatoHackathon.CONCLUSO) continue;
            verifica(h.aperto(ora) && gruppo.utenti().size() < h.capienza() && !h.nelloStaff(utente),
                    CONFLITTO, "Ingresso incompatibile con un evento del team");
        }
        gruppo.aggiungiMembro(nuovo);
    }

    public Team.Vista mio(long utente) {
        return di(utente, false).vista();
    }

    Utente libero(long id) {
        Utente utente = utenti.perModifica(id);
        verifica(team.membro(id).isEmpty(), CONFLITTO, "Utente già in un team");
        return utente;
    }

    public Team di(long utente, boolean soloLeader) {
        MembroTeam membro = team.membro(utente)
                .orElseThrow(() -> new Errore(VIETATO, "Devi appartenere a un team"));
        verifica(!soloLeader || membro.ruolo == RuoloTeam.LEADER, VIETATO, "Operazione riservata al leader");
        return membro.team;
    }
}
