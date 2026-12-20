package it.unicam.hackhub.utenti;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class UtenteService {
    private final RepositoryUtente utenti;

    public UtenteService(RepositoryUtente utenti) {
        this.utenti = utenti;
    }

    public RepositoryUtente.Ruoli ruoli(long utente) {
        return utenti.ruoli(utente);
    }

    public List<Utente.Profilo> elenco(boolean liberi) {
        return utenti.elenco(liberi).stream().map(Utente::profilo).toList();
    }
}
