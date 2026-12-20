package it.unicam.hackhub.eventi;

import it.unicam.hackhub.Repository;
import jakarta.persistence.EntityManager;

@org.springframework.stereotype.Repository
public class RepositoryValutazione extends Repository<Valutazione> {
    public RepositoryValutazione(EntityManager em) {
        super(em, Valutazione.class);
    }
}
