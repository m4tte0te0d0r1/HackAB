package it.unicam.hackhub.eventi;

import it.unicam.hackhub.Entita;
import it.unicam.hackhub.team.Team;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"team_id", "evento_id"}))
public class Iscrizione extends Entita {
    @ManyToOne(optional = false)
    Team team;
    @ManyToOne(optional = false)
    Hackathon evento;
    @Enumerated(EnumType.STRING)
    StatoIscrizione stato;
    Instant dataIscrizione;
    Instant dataDisiscrizione;
    Instant dataSqualifica;

    protected Iscrizione() {}

    Iscrizione(Team team, Hackathon evento, Instant ora) {
        this.team = team;
        this.evento = evento;
        iscrivi(ora);
    }

    void iscrivi(Instant ora) {
        stato = StatoIscrizione.ISCRITTO;
        dataIscrizione = ora;
        dataDisiscrizione = null;
    }

    public Hackathon evento() { return evento; }

    public record Vista(long teamId, long hackathonId, StatoIscrizione stato, Instant dataIscrizione,
                        Instant dataDisiscrizione, Instant dataSqualifica) {}

    Vista vista() {
        return new Vista(team.id(), evento.id(), stato, dataIscrizione, dataDisiscrizione, dataSqualifica);
    }
}
