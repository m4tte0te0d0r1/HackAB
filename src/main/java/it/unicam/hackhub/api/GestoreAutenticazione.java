package it.unicam.hackhub.api;

import it.unicam.hackhub.utenti.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api")
class GestoreAutenticazione {
    private final AuthService auth;
    private final Sessioni sessioni;
    private final UtenteService utenti;

    GestoreAutenticazione(AuthService auth, Sessioni sessioni, UtenteService utenti) {
        this.utenti = utenti;
        this.auth = auth;
        this.sessioni = sessioni;
    }

    record Accesso(String token, Utente.Profilo utente, RepositoryUtente.Ruoli ruoli) {}

    @PostMapping("/auth/registrazione") @ResponseStatus(CREATED)
    Utente.Profilo registra(@RequestBody AuthService.Registrazione dati) {
        return auth.registra(dati);
    }

    @PostMapping("/auth/login")
    Accesso login(@RequestBody AuthService.Credenziali dati) {
        var utente = auth.login(dati);
        var ruoli = utenti.ruoli(utente.id());
        return new Accesso(sessioni.apri(utente.id()), utente, ruoli);
    }

    @PostMapping("/auth/logout") @ResponseStatus(NO_CONTENT)
    void logout(@RequestHeader("Authorization") String header) { sessioni.chiudi(header); }

    @GetMapping("/utenti")
    List<Utente.Profilo> utenti(@RequestParam(defaultValue = "false") boolean liberi) {
        return utenti.elenco(liberi);
    }
}
