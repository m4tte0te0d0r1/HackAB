package it.unicam.hackhub.eventi;

import it.unicam.hackhub.Repository;
import jakarta.persistence.EntityManager;
import java.util.Optional;

@org.springframework.stereotype.Repository
public class RepositorySottomissione extends Repository<Sottomissione> {
    public RepositorySottomissione(EntityManager em) {
        super(em, Sottomissione.class);
    }

    Optional<Sottomissione> per(Iscrizione iscrizione) {
        return em.createQuery("from Sottomissione where iscrizione = :i", Sottomissione.class)
                .setParameter("i", iscrizione).getResultStream().findFirst();
    }
}
