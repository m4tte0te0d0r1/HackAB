package it.unicam.hackhub.messaggi;

import it.unicam.hackhub.Repository;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

@org.springframework.stereotype.Repository
public class MessaggioRepository extends Repository<Messaggio> {
    public MessaggioRepository(EntityManager em) { super(em, Messaggio.class); }

    List<Messaggio> ricevuti(long utente) {
        return em.createQuery("""
                select m from Messaggio m join m.destinatari d
                join fetch m.mittente join fetch m.hackathon
                where d.id = :utente order by m.dataInvio desc, m.id desc
                """, Messaggio.class).setParameter("utente", utente).getResultList();
    }

    Optional<Messaggio> ricevuto(long utente, long id) {
        return em.createQuery("""
                select m from Messaggio m join m.destinatari d
                where m.id = :id and d.id = :utente
                """, Messaggio.class).setParameter("utente", utente).setParameter("id", id)
                .getResultList().stream().findFirst();
    }
}
