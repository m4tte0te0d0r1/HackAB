package it.unicam.hackhub.utenti;

import java.util.List;

public class UtenteService {
    private final RepositoryUtente utenti;

    public UtenteService(RepositoryUtente utenti) {
        this.utenti = utenti;
    }

    public List<Utente.Profilo> elenco(boolean liberi) {
        return utenti.elenco(liberi).stream().map(Utente::profilo).toList();
    }
}
