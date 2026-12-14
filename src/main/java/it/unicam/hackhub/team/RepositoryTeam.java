package it.unicam.hackhub.team;

import it.unicam.hackhub.Repository;
import jakarta.persistence.EntityManager;
import java.util.Optional;

@org.springframework.stereotype.Repository
public class RepositoryTeam extends Repository<Team> {
    public RepositoryTeam(EntityManager em) {
        super(em, Team.class);
    }

    Optional<MembroTeam> membro(long utente) {
        return em.createQuery("from MembroTeam m where m.utente.id = :id", MembroTeam.class)
                .setParameter("id", utente).getResultList().stream().findFirst();
    }

    boolean esisteNome(String nome) {
        return em.createQuery("select count(t) from Team t where lower(t.nome) = lower(:nome)", Long.class)
                .setParameter("nome", nome).getSingleResult() > 0;
    }
}
