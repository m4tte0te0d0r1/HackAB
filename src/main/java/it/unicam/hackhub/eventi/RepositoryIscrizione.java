package it.unicam.hackhub.eventi;

import it.unicam.hackhub.Repository;
import it.unicam.hackhub.team.Team;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

@org.springframework.stereotype.Repository
public class RepositoryIscrizione extends Repository<Iscrizione> {
    public RepositoryIscrizione(EntityManager em) {
        super(em, Iscrizione.class);
    }

    public List<Iscrizione> attive(Team team) {
        return em.createQuery("from Iscrizione where team = :team and stato = :stato", Iscrizione.class)
                .setParameter("team", team).setParameter("stato", StatoIscrizione.ISCRITTO).getResultList();
    }

    List<Iscrizione> partecipanti(Hackathon evento) {
        return em.createQuery("from Iscrizione where evento = :evento and stato = :stato", Iscrizione.class)
                .setParameter("evento", evento).setParameter("stato", StatoIscrizione.ISCRITTO).getResultList();
    }

    Optional<Iscrizione> cerca(long team, long evento) {
        return em.createQuery("from Iscrizione i where i.team.id = :team and i.evento.id = :evento", Iscrizione.class)
                .setParameter("team", team).setParameter("evento", evento).getResultStream().findFirst();
    }
}
