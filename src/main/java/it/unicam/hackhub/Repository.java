package it.unicam.hackhub;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

public abstract class Repository<T extends Entita> {
    protected final EntityManager em;
    private final Class<T> tipo;

    protected Repository(EntityManager em, Class<T> tipo) {
        this.em = em;
        this.tipo = tipo;
    }

    public T salva(T valore) {
        em.persist(valore);
        return valore;
    }

    public T trova(long id) {
        return cerca(id, LockModeType.NONE);
    }

    public T perModifica(long id) {
        return cerca(id, LockModeType.PESSIMISTIC_WRITE);
    }

    private T cerca(long id, LockModeType lock) {
        T valore = em.find(tipo, id, lock);
        if (valore == null) throw new Errore(Errore.Tipo.ASSENTE, tipo.getSimpleName() + " inesistente");
        return valore;
    }
}
