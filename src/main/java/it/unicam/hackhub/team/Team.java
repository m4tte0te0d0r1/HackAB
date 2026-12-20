package it.unicam.hackhub.team;

import it.unicam.hackhub.Entita;
import it.unicam.hackhub.utenti.Utente;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

import static it.unicam.hackhub.Errore.testo;

@Entity
public class Team extends Entita {
    @Column(unique = true, nullable = false)
    private String nome;
    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    List<MembroTeam> membri = new ArrayList<>();

    protected Team() {}

    Team(String nome, Utente fondatore) {
        this.nome = testo(nome, 80);
        membri.add(new MembroTeam(this, fondatore, RuoloTeam.LEADER));
    }

    void aggiungiMembro(Utente utente) {
        membri.add(new MembroTeam(this, utente, RuoloTeam.MEMBER));
    }

    public String nome() { return nome; }

    public List<Long> utenti() {
        return membri.stream().map(m -> m.utente.id()).toList();
    }

    public record Vista(long id, String nome, List<MembroTeam.Vista> membri) {}

    public Vista vista() {
        return new Vista(id(), nome, membri.stream().map(MembroTeam::vista).toList());
    }
}
