package it.unicam.hackhub.team;

import it.unicam.hackhub.Errore;
import it.unicam.hackhub.utenti.RepositoryUtente;
import it.unicam.hackhub.utenti.Utente;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.*;

public class TeamService {
    private final RepositoryTeam team;
    private final RepositoryUtente utenti;

    public TeamService(RepositoryTeam team, RepositoryUtente utenti) {
        this.team = team;
        this.utenti = utenti;
    }

    public Team.Vista crea(long utente, String nome) {
        Utente fondatore = libero(utente);
        verifica(!team.esisteNome(testo(nome, 80)), CONFLITTO, "Nome team occupato");
        return team.salva(new Team(nome, fondatore)).vista();
    }

    Utente libero(long id) {
        Utente utente = utenti.perModifica(id);
        verifica(team.membro(id).isEmpty(), CONFLITTO, "Utente già in un team");
        return utente;
    }

    public Team di(long utente) {
        MembroTeam membro = team.membro(utente)
                .orElseThrow(() -> new Errore(VIETATO, "Devi appartenere a un team"));
        return membro.team;
    }
}
