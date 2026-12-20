package it.unicam.hackhub.utenti;

import it.unicam.hackhub.Entita;
import jakarta.persistence.*;
import java.util.Locale;

import static it.unicam.hackhub.Errore.testo;

@Entity
public class Utente extends Entita {
    private String nome;
    private String cognome;
    @Column(unique = true, nullable = false)
    private String nickname;
    @Column(unique = true, nullable = false)
    private String email;
    private String passwordHash;

    protected Utente() {}

    public Utente(String nome, String cognome, String nickname, String email, String passwordHash) {
        this.nome = testo(nome, 80);
        this.cognome = testo(cognome, 80);
        this.nickname = testo(nickname, 40).toLowerCase(Locale.ROOT);
        this.email = testo(email, 254).toLowerCase(Locale.ROOT);
        this.passwordHash = passwordHash;
    }

    public String email() { return email; }

    String passwordHash() { return passwordHash; }

    public record Profilo(long id, String nome, String cognome, String nickname) {}

    public Profilo profilo() {
        return new Profilo(id(), nome, cognome, nickname);
    }
}
