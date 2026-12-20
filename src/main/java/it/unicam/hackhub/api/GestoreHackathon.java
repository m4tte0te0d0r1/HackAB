package it.unicam.hackhub.api;

import it.unicam.hackhub.eventi.*;
import it.unicam.hackhub.utenti.Utente;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/hackathon")
class GestoreHackathon {
    private final HackathonService eventi;
    private final StaffService staff;

    GestoreHackathon(HackathonService eventi, StaffService staff) {
        this.eventi = eventi;
        this.staff = staff;
    }

    @GetMapping
    List<Hackathon.Vista> catalogo(@RequestParam(required = false) StatoHackathon stato) {
        return stato == null ? eventi.aperti() : eventi.getEventiByStato(stato);
    }

    @GetMapping("/{id}")
    Hackathon.Vista dettaglio(@PathVariable long id) {
        return eventi.dettaglio(id);
    }

    @PostMapping @ResponseStatus(CREATED)
    Hackathon.Vista crea(@Attore Long utente, @RequestBody HackathonBuilder.Dati dati) {
        return eventi.crea(utente, dati);
    }

    @GetMapping("/{id}/candidati-mentori")
    List<Utente.Profilo> candidati(@Attore Long utente, @PathVariable long id) {
        return staff.candidati(utente, id);
    }

    @PostMapping("/{id}/mentori") @ResponseStatus(NO_CONTENT)
    void aggiungi(@Attore Long utente, @PathVariable long id, @RequestBody List<Long> mentori) {
        staff.aggiungiMentori(utente, id, mentori);
    }

    @GetMapping("/{id}/classifica")
    ProclamazioneService.Classifica classifica(@Attore Long utente, @PathVariable long id) {
        return eventi.classifica(utente, id);
    }

    @PostMapping("/{id}/proclamazione")
    ProclamazioneService.Classifica proclama(@Attore Long utente, @PathVariable long id,
                                            @RequestBody ProclamazioneService.Classifica anteprima) {
        return eventi.proclamaTeamVincitore(utente, id, anteprima);
    }

}
