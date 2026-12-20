package it.unicam.hackhub.team;

import it.unicam.hackhub.Entita;
import it.unicam.hackhub.utenti.Utente;
import jakarta.persistence.*;

@Entity
public class MembroTeam extends Entita {
    @OneToOne(optional = false)
    @JoinColumn(unique = true)
    Utente utente;
    @ManyToOne(optional = false)
    Team team;
    @Enumerated(EnumType.STRING)
    RuoloTeam ruolo;

    protected MembroTeam() {}

    MembroTeam(Team team, Utente utente, RuoloTeam ruolo) {
        this.team = team;
        this.utente = utente;
        this.ruolo = ruolo;
    }

    public record Vista(Utente.Profilo utente, RuoloTeam ruolo) {}

    Vista vista() { return new Vista(utente.profilo(), ruolo); }
}
