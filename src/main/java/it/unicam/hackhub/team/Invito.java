package it.unicam.hackhub.team;

import it.unicam.hackhub.Entita;
import it.unicam.hackhub.utenti.Utente;
import jakarta.persistence.*;

@Entity
public class Invito extends Entita {
    @ManyToOne(optional = false)
    Team team;
    @ManyToOne(optional = false)
    Utente mittente;
    @ManyToOne(optional = false)
    Utente destinatario;
    @Enumerated(EnumType.STRING)
    StatoInvito stato = StatoInvito.IN_ATTESA;

    protected Invito() {}

    Invito(Team team, Utente mittente, Utente destinatario) {
        this.team = team;
        this.mittente = mittente;
        this.destinatario = destinatario;
    }

    public record Vista(long id, long teamId, String nomeTeam, long mittenteId, long destinatarioId, StatoInvito stato) {}

    Vista vista() {
        return new Vista(id(), team.id(), team.vista().nome(), mittente.id(), destinatario.id(), stato);
    }
}
