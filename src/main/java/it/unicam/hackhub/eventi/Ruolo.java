package it.unicam.hackhub.eventi;

import it.unicam.hackhub.utenti.Utente;
import jakarta.persistence.*;

@Embeddable
public class Ruolo {
    @ManyToOne(optional = false)
    Utente utente;
    @Enumerated(EnumType.STRING)
    TipoStaff tipo;

    protected Ruolo() {}

    Ruolo(Utente utente, TipoStaff tipo) {
        this.utente = utente;
        this.tipo = tipo;
    }
}
