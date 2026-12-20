package it.unicam.hackhub.api;

import it.unicam.hackhub.eventi.*;
import it.unicam.hackhub.team.Team;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hackathon/{evento}")
class GestoreIscrizioni {
    private final IscrizioneService iscrizioni;

    GestoreIscrizioni(IscrizioneService iscrizioni) { this.iscrizioni = iscrizioni; }

    @GetMapping("/partecipanti")
    List<Team.Vista> partecipanti(@Attore Long utente, @PathVariable long evento) {
        return iscrizioni.getTeamIscritti(utente, evento);
    }

    @GetMapping("/partecipanti/{team}")
    Team.Vista partecipante(@Attore Long utente, @PathVariable long evento, @PathVariable long team) {
        return iscrizioni.partecipante(utente, evento, team);
    }

    @PutMapping("/iscrizione")
    Iscrizione.Vista iscrivi(@Attore Long utente, @PathVariable long evento) {
        return iscrizioni.iscrivi(utente, evento);
    }

    @DeleteMapping("/iscrizione")
    Iscrizione.Vista ritira(@Attore Long utente, @PathVariable long evento) {
        return iscrizioni.disiscrivi(utente, evento);
    }
}
