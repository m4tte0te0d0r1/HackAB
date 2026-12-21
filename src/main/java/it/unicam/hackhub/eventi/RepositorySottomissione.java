package it.unicam.hackhub.eventi;

import it.unicam.hackhub.Repository;
import jakarta.persistence.EntityManager;
import java.util.List;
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

    Sottomissione sostituisci(Sottomissione nuova) {
        per(nuova.iscrizione).ifPresent(precedente -> {
            em.remove(precedente);
            // Libera il vincolo univoco sull'iscrizione nella stessa transazione dell'inserimento.
            em.flush();
        });
        return salva(nuova);
    }

    List<Sottomissione> ammesse(Hackathon evento) {
        return em.createQuery("""
                select s from Sottomissione s join fetch s.iscrizione i
                join fetch i.team left join fetch s.valutazione
                where i.evento = :evento and i.stato = :attiva
                    and s.dataInserimento >= :inizio and s.dataInserimento < :fine
                order by s.dataInserimento, s.id
                """, Sottomissione.class)
                .setParameter("evento", evento).setParameter("attiva", StatoIscrizione.ISCRITTO)
                .setParameter("inizio", evento.dataInizio).setParameter("fine", evento.fine())
                .getResultList();
    }

}
