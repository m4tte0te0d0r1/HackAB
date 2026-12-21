package it.unicam.hackhub.eventi;

import it.unicam.hackhub.Entita;
import jakarta.persistence.*;
import java.time.Instant;

import static it.unicam.hackhub.Errore.testo;

@Entity
public class Sottomissione extends Entita {
    @OneToOne(optional = false)
    Iscrizione iscrizione;
    private String nome;
    @Enumerated(EnumType.STRING)
    private TipoFormato formato;
    @Column(length = 2000)
    private String link;
    @Lob
    private byte[] file;
    private Instant dataInserimento;

    @OneToOne(mappedBy = "sottomissione")
    private Valutazione valutazione;

    protected Sottomissione() {}

    Sottomissione(Iscrizione iscrizione, Dati dati, Instant ora) {
        this.iscrizione = iscrizione;
        nome = testo(dati.nome(), 150);
        formato = dati.formato();
        link = dati.link();
        file = dati.file();
        dataInserimento = ora;
    }

    // Ogni versione accettata è una nuova riga. L'IDENTITY ordina anche invii nello stesso istante.
    Long ordineAcquisizione() { return id(); }

    public record Riepilogo(long id, String nome, TipoFormato formato, Instant dataInserimento,
                            long ordineAcquisizione, long teamId, String nomeTeam, Boolean valutata) {}

    Riepilogo riepilogo(boolean giudice) {
        var team = iscrizione.team;
        return new Riepilogo(id(), nome, formato, dataInserimento, ordineAcquisizione(), team.id(), team.nome(),
                giudice ? valutata() : null);
    }

    boolean valutata() { return valutazione != null; }
    Valutazione valutazione() { return valutazione; }
    Instant dataInserimento() { return dataInserimento; }

    Valutazione valuta(Valutazione.Dati dati, Instant ora) {
        valutazione = new Valutazione(this, dati, ora);
        return valutazione;
    }

    public record Dati(String nome, TipoFormato formato, String link, byte[] file) {}
    public record Vista(long id, long teamId, Instant dataInserimento, long ordineAcquisizione, Dati dati) {}

    Vista vista() {
        return new Vista(id(), iscrizione.team.id(), dataInserimento, ordineAcquisizione(), new Dati(nome, formato, link, file));
    }
}
