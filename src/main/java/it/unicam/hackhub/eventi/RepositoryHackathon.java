package it.unicam.hackhub.eventi;

import it.unicam.hackhub.Repository;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.List;

@org.springframework.stereotype.Repository
public class RepositoryHackathon extends Repository<Hackathon> {
    public RepositoryHackathon(EntityManager em) {
        super(em, Hackathon.class);
    }

    List<Hackathon> aperti(Instant ora) {
        return em.createQuery("from Hackathon where scadenzaIscrizione > :ora order by dataInizio, id", Hackathon.class)
                .setParameter("ora", ora).getResultList();
    }

    List<Hackathon> catalogo() {
        return em.createQuery("from Hackathon order by dataInizio, id", Hackathon.class).getResultList();
    }

    boolean esisteNome(String nome) {
        return em.createQuery("select count(h) from Hackathon h where lower(h.nome) = lower(:nome)", Long.class)
                .setParameter("nome", nome).getSingleResult() > 0;
    }
}
