package it.unicam.hackhub.eventi;

import it.unicam.hackhub.Repository;
import jakarta.persistence.EntityManager;

public class RepositoryHackathon extends Repository<Hackathon> {
    public RepositoryHackathon(EntityManager em) {
        super(em, Hackathon.class);
    }

    boolean esisteNome(String nome) {
        return em.createQuery("select count(h) from Hackathon h where lower(h.nome) = lower(:nome)", Long.class)
                .setParameter("nome", nome).getSingleResult() > 0;
    }
}
