package it.unicam.hackhub.team;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import it.unicam.hackhub.utenti.RepositoryUtente;
import it.unicam.hackhub.utenti.Utente;
import java.util.List;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.*;

@Service
@Transactional
public class InvitoService {
    private final RepositoryInvito inviti;
    private final RepositoryUtente utenti;
    private final TeamService teams;

    public InvitoService(RepositoryInvito inviti, RepositoryUtente utenti, TeamService teams) {
        this.inviti = inviti;
        this.utenti = utenti;
        this.teams = teams;
    }

    public Invito.Vista invita(long leader, long destinatario) {
        Team team = teams.di(leader, true);
        Utente invitato = teams.libero(destinatario);
        verifica(inviti.pendenti(destinatario).stream().noneMatch(i -> i.team.equals(team)),
                CONFLITTO, "Invito già pendente");
        return inviti.salva(new Invito(team, utenti.trova(leader), invitato)).vista();
    }

    public List<Invito.Vista> ricevuti(long utente) {
        return inviti.pendenti(utente).stream().map(Invito::vista).toList();
    }

    public Invito.Vista rispondi(long utente, long id, boolean accetta) {
        Invito invito = inviti.perModifica(id);
        verifica(invito.destinatario.id() == utente, VIETATO, "Invito altrui");
        verifica(invito.stato == StatoInvito.IN_ATTESA, CONFLITTO, "Invito già gestito");
        if (accetta) {
            teams.unisci(invito.team, utente);
            inviti.pendenti(utente).forEach(i -> i.stato = StatoInvito.RIFIUTATO);
        }
        invito.stato = accetta ? StatoInvito.ACCETTATO : StatoInvito.RIFIUTATO;
        return invito.vista();
    }
}
