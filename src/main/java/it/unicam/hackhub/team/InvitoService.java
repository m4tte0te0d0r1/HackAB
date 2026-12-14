package it.unicam.hackhub.team;

import it.unicam.hackhub.utenti.RepositoryUtente;
import it.unicam.hackhub.utenti.Utente;
import java.util.List;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.*;

public class InvitoService {
    private final RepositoryInvito inviti;
    private final RepositoryUtente utenti;
    private final TeamService teams;

    public InvitoService(RepositoryInvito inviti, RepositoryUtente utenti, TeamService teams) {
        this.inviti = inviti;
        this.utenti = utenti;
        this.teams = teams;
    }

    public Invito.Vista invita(long mittente, long destinatario) {
        Team team = teams.di(mittente);
        Utente invitato = teams.libero(destinatario);
        verifica(inviti.pendenti(destinatario).stream().noneMatch(i -> i.team.equals(team)),
                CONFLITTO, "Invito già pendente");
        return inviti.salva(new Invito(team, utenti.trova(mittente), invitato)).vista();
    }

    public List<Invito.Vista> ricevuti(long utente) {
        return inviti.pendenti(utente).stream().map(Invito::vista).toList();
    }

    public Invito.Vista rispondi(long utente, long id, boolean accetta) {
        Invito invito = inviti.perModifica(id);
        verifica(invito.destinatario.id() == utente, VIETATO, "Invito altrui");
        verifica(invito.stato == StatoInvito.IN_ATTESA, CONFLITTO, "Invito già gestito");
        if (accetta) {
            invito.team.aggiungiMembro(teams.libero(utente));
            inviti.pendenti(utente).forEach(i -> i.stato = StatoInvito.RIFIUTATO);
        }
        invito.stato = accetta ? StatoInvito.ACCETTATO : StatoInvito.RIFIUTATO;
        return invito.vista();
    }
}
