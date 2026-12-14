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

    protected MembroTeam() {}

    MembroTeam(Team team, Utente utente) {
        this.team = team;
        this.utente = utente;
    }

    public record Vista(Utente.Profilo utente) {}

    Vista vista() { return new Vista(utente.profilo()); }
}
