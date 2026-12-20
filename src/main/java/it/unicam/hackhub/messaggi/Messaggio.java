package it.unicam.hackhub.messaggi;

import it.unicam.hackhub.Entita;
import it.unicam.hackhub.team.Team;
import it.unicam.hackhub.eventi.Hackathon;
import it.unicam.hackhub.utenti.Utente;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
public class Messaggio extends Entita {
    @ManyToOne(optional = false)
    Utente mittente;
    @ManyToOne(optional = false)
    Hackathon hackathon;
    @ManyToMany
    @JoinTable(name = "messaggio_destinatari",
            joinColumns = @JoinColumn(name = "messaggio_id"),
            inverseJoinColumns = @JoinColumn(name = "utente_id"))
    Set<Utente> destinatari = new LinkedHashSet<>();
    @Column(nullable = false, length = 2000)
    String contenuto;
    @Column(nullable = false)
    Instant dataInvio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(40) default 'COMUNICAZIONE'")
    CategoriaMessaggio categoriaMessaggio = CategoriaMessaggio.COMUNICAZIONE;
    @Column(length = 150)
    String oggetto;
    @ManyToOne
    Team teamRichiedente;
    String statoRichiesta;

    protected Messaggio() {}

    Messaggio(Utente mittente, Hackathon hackathon, Set<Utente> destinatari, String contenuto, Instant dataInvio) {
        this.mittente = mittente;
        this.hackathon = hackathon;
        this.destinatari.addAll(destinatari);
        this.contenuto = contenuto;
        this.dataInvio = dataInvio;
    }
}
