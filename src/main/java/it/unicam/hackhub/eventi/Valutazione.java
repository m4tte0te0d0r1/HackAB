package it.unicam.hackhub.eventi;

import it.unicam.hackhub.Entita;
import jakarta.persistence.*;
import java.time.Instant;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.DATI;

@Entity
public class Valutazione extends Entita {
    @OneToOne(optional = false)
    @JoinColumn(nullable = false, unique = true)
    private Sottomissione sottomissione;
    @Column(nullable = false)
    Instant dataValutazione;
    @Column(nullable = false)
    int voto;
    @Column(nullable = false, length = 2000)
    String commento;

    protected Valutazione() {}

    public record Dati(Integer voto, String commento) {
        public Dati {
            verifica(voto != null && voto >= 0 && voto <= 10, DATI, "Inserire un voto intero da 0 a 10");
            commento = testo(commento, 2000);
        }
    }

    Valutazione(Sottomissione consegna, Dati dati, Instant ora) {
        sottomissione = consegna;
        voto = dati.voto();
        commento = dati.commento();
        dataValutazione = ora;
    }
}
