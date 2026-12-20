package it.unicam.hackhub.messaggi;

import it.unicam.hackhub.utenti.Utente;

@FunctionalInterface
public interface MessaggioObserver {
    void onMessaggio(Messaggio messaggio, Utente destinatario);

    default void onDisservizio(String evento, Utente organizzatore) {}

}
