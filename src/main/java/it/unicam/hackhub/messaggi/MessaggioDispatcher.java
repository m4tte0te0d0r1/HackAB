package it.unicam.hackhub.messaggi;

import it.unicam.hackhub.utenti.Utente;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class MessaggioDispatcher {
    private static final Logger log = LoggerFactory.getLogger(MessaggioDispatcher.class);
    private final List<MessaggioObserver> observers;

    public MessaggioDispatcher(List<MessaggioObserver> observers) {
        this.observers = List.copyOf(observers);
    }

    public enum Esito { DISATTIVATE, INVIATE, PARZIALI, FALLITE }

    Esito dispatch(Messaggio messaggio) {
        if (observers.isEmpty()) return Esito.DISATTIVATE;
        int fallite = 0;
        for (var destinatario : messaggio.destinatari) {
            for (var observer : observers) {
                try {
                    observer.onMessaggio(messaggio, destinatario);
                } catch (RuntimeException errore) {
                    fallite++;
                    log.warn("Notifica fallita per messaggio {} e utente {} ({})",
                            messaggio.id(), destinatario.id(), errore.getClass().getSimpleName());
                }
            }
        }
        if (fallite == 0) return Esito.INVIATE;
        return fallite == observers.size() * messaggio.destinatari.size() ? Esito.FALLITE : Esito.PARZIALI;
    }

    void disservizio(String evento, Utente organizzatore) {
        log.warn("Salvataggio richiesta di supporto fallito per organizzatore {}", organizzatore.id());
        for (var observer : observers) {
            try {
                observer.onDisservizio(evento, organizzatore);
            } catch (RuntimeException errore) {
                log.warn("Avviso di disservizio fallito per organizzatore {}", organizzatore.id());
            }
        }
    }

}
