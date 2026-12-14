package it.unicam.hackhub.utenti;

import it.unicam.hackhub.Repository;
import jakarta.persistence.EntityManager;
import java.util.List;

public class RepositoryUtente extends Repository<Utente> {
    public RepositoryUtente(EntityManager em) {
        super(em, Utente.class);
    }

    public List<Utente> elenco(boolean liberi) {
        String filtro = liberi ? " where not exists (select m from MembroTeam m where m.utente = u)" : "";
        return em.createQuery("from Utente u" + filtro + " order by u.nickname", Utente.class).getResultList();
    }
}
