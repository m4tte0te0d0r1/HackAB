package it.unicam.hackhub.utenti;

import it.unicam.hackhub.Repository;
import it.unicam.hackhub.eventi.TipoStaff;
import it.unicam.hackhub.team.RuoloTeam;
import jakarta.persistence.EntityManager;
import java.util.List;

@org.springframework.stereotype.Repository
public class RepositoryUtente extends Repository<Utente> {
    public RepositoryUtente(EntityManager em) {
        super(em, Utente.class);
    }

    java.util.Optional<Utente> perEmail(String email) {
        return em.createQuery("from Utente where email = :email", Utente.class)
                .setParameter("email", email).getResultStream().findFirst();
    }

    boolean nicknameOccupato(String nickname, long escluso) {
        return em.createQuery("select count(u) from Utente u where u.nickname = :nick and u.id <> :id", Long.class)
                .setParameter("nick", nickname).setParameter("id", escluso).getSingleResult() > 0;
    }

    public record Incarico(Long eventoId, TipoStaff ruolo) {}
    public record Appartenenza(Long teamId, RuoloTeam ruolo) {}
    public record Ruoli(Appartenenza team, List<Incarico> staff) {}

    public Ruoli ruoli(long utente) {
        var team = em.createQuery("select m.team.id, m.ruolo from MembroTeam m where m.utente.id = :id",
                        Appartenenza.class)
                .setParameter("id", utente).getResultList().stream().findFirst().orElse(null);
        var staff = em.createQuery("""
                select h.id, r.tipo from Hackathon h join h.staff r
                where r.utente.id = :id order by h.id
                """, Incarico.class).setParameter("id", utente).getResultList();
        return new Ruoli(team, staff);
    }

    public List<Utente> elenco(boolean liberi) {
        String filtro = liberi ? " where not exists (select m from MembroTeam m where m.utente = u)" : "";
        return em.createQuery("from Utente u" + filtro + " order by u.nickname", Utente.class).getResultList();
    }
}
