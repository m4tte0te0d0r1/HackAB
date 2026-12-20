package it.unicam.hackhub.eventi;

import it.unicam.hackhub.Entita;
import it.unicam.hackhub.team.Team;
import it.unicam.hackhub.utenti.Utente;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.*;
import static it.unicam.hackhub.eventi.StatoHackathon.*;

@Entity
public class Hackathon extends Entita {
    @Column(unique = true, nullable = false)
    String nome;
    @Column(length = 8000)
    String regolamento;
    String luogo;
    Instant scadenzaIscrizione;
    Instant dataInizio;
    Instant dataFine;
    BigDecimal premio;
    int dimensioneMaxTeam;
    Instant dataInizioValutazione;
    @ElementCollection
    @CollectionTable(name = "staff", joinColumns = @JoinColumn(name = "evento_id"),
            uniqueConstraints = @UniqueConstraint(columnNames = {"evento_id", "utente_id"}))
    List<Ruolo> staff = new ArrayList<>();

    @ManyToOne
    private Team teamVincitore;

    void proclama(Team team) {
        verifica(teamVincitore == null, CONFLITTO, "Vincitore già proclamato");
        teamVincitore = team;
    }

    Long vincitoreId() { return teamVincitore == null ? null : teamVincitore.id(); }

    protected Hackathon() {}

    public StatoHackathon stato(Instant ora) {
        if (teamVincitore != null) return CONCLUSO;
        if (ora.isBefore(dataInizio)) return IN_ISCRIZIONE;
        if (ora.isBefore(dataInizioValutazione)) return IN_CORSO;
        return IN_VALUTAZIONE;
    }

    public String nome() { return nome; }

    public boolean aperto(Instant ora) { return ora.isBefore(scadenzaIscrizione); }
    public Instant fine() { return dataFine; }
    public int capienza() { return dimensioneMaxTeam; }

    public boolean sovrapposto(Hackathon altro) {
        return dataInizio.isBefore(altro.dataFine) && altro.dataInizio.isBefore(dataFine);
    }

    public void richiediStaff(long id) {
        verifica(nelloStaff(id), VIETATO, "Incarico richiesto per questo evento");
    }

    public List<Utente> incaricati(TipoStaff tipo) {
        return staff.stream().filter(r -> r.tipo == tipo).map(r -> r.utente).toList();
    }

    public boolean giudice(long id) {
        return staff.stream().anyMatch(r -> r.utente.id() == id && r.tipo == TipoStaff.GIUDICE);
    }

    public boolean nelloStaff(long id) {
        return staff.stream().anyMatch(r -> r.utente.id() == id);
    }

    public void richiedi(long id, TipoStaff tipo) {
        verifica(staff.stream().anyMatch(r -> r.utente.id() == id && r.tipo == tipo),
                VIETATO, "Ruolo richiesto per questo evento: " + tipo);
    }

    @ElementCollection
    @Column(length = 2000)
    private List<String> annunci = new ArrayList<>();

    public record Vista(long id, String nome, String regolamento, String luogo, Instant scadenzaIscrizione,
                        Instant dataInizio, Instant dataFine, BigDecimal premio, int dimensioneMaxTeam,
                        StatoHackathon stato, boolean iscrizioniAperte, Instant dataInizioValutazione,
                        List<String> annunci, Long teamVincitoreId) {}

    public Vista vista(Instant ora) {
        return new Vista(id(), nome, regolamento, luogo, scadenzaIscrizione, dataInizio, dataFine,
                premio, dimensioneMaxTeam, stato(ora), aperto(ora), dataInizioValutazione, List.copyOf(annunci), vincitoreId());
    }
}
