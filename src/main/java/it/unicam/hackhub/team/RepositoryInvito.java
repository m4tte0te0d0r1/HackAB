package it.unicam.hackhub.team;

import it.unicam.hackhub.Repository;
import jakarta.persistence.EntityManager;
import java.util.List;

@org.springframework.stereotype.Repository
public class RepositoryInvito extends Repository<Invito> {
    public RepositoryInvito(EntityManager em) {
        super(em, Invito.class);
    }

    List<Invito> pendenti(long id) {
        return em.createQuery("from Invito i where i.destinatario.id = :id and i.stato = :stato", Invito.class)
                .setParameter("id", id).setParameter("stato", StatoInvito.IN_ATTESA).getResultList();
    }
}
