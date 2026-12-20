package it.unicam.hackhub.utenti;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.*;

@Service
@Transactional
public class AuthService {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(11);
    private final RepositoryUtente utenti;

    public AuthService(RepositoryUtente utenti) { this.utenti = utenti; }

    public record Registrazione(String nome, String cognome, String nickname, String email, String password) {}
    public record Credenziali(String email, String password) {}

    public Utente.Profilo registra(Registrazione dati) {
        String email = email(dati.email());
        String nick = nickname(dati.nickname(), 0);
        verifica(utenti.perEmail(email).isEmpty(), CONFLITTO, "Email già registrata");
        verifica(passwordValida(dati.password()), DATI, "Password di almeno 8 caratteri e massimo 72 byte");
        var utente = new Utente(dati.nome(), dati.cognome(), nick, email,
                encoder.encode(dati.password()));
        return utenti.salva(utente).profilo();
    }

    public Utente.Profilo login(Credenziali dati) {
        Utente u = utenti.perEmail(email(dati.email())).orElse(null);
        verifica(u != null && passwordValida(dati.password()) && encoder.matches(dati.password(), u.passwordHash()),
                ACCESSO, "Credenziali non valide");
        return u.profilo();
    }

    private boolean passwordValida(String password) {
        return password != null && !password.isBlank() && password.length() >= 8
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    private String email(String valore) {
        String email = testo(valore, 254).toLowerCase(Locale.ROOT);
        verifica(email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"), DATI, "Email non valida");
        return email;
    }

    private String nickname(String valore, long id) {
        String nick = testo(valore, 40).toLowerCase(Locale.ROOT);
        verifica(!utenti.nicknameOccupato(nick, id), CONFLITTO, "Nickname già utilizzato");
        return nick;
    }
}
