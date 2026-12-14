package it.unicam.hackhub.api;

import it.unicam.hackhub.team.*;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/team")
class GestoreTeam {
    private final TeamService teams;

    GestoreTeam(TeamService teams) { this.teams = teams; }

    record Nuovo(String nome) {}

    @PostMapping @ResponseStatus(CREATED)
    Team.Vista crea(@Attore Long utente, @RequestBody Nuovo dati) { return teams.crea(utente, dati.nome()); }

    @GetMapping
    Team.Vista mio(@Attore Long utente) { return teams.mio(utente); }
}
