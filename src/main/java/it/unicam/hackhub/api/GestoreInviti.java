package it.unicam.hackhub.api;

import it.unicam.hackhub.team.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/api/inviti")
class GestoreInviti {
    private final InvitoService inviti;

    GestoreInviti(InvitoService inviti) { this.inviti = inviti; }

    record Nuovo(long destinatarioId) {}

    @PostMapping @ResponseStatus(CREATED)
    Invito.Vista invita(@Attore Long utente, @RequestBody Nuovo dati) {
        return inviti.invita(utente, dati.destinatarioId());
    }

    @GetMapping
    List<Invito.Vista> ricevuti(@Attore Long utente) { return inviti.ricevuti(utente); }

    @PutMapping("/{id}")
    Invito.Vista rispondi(@Attore Long utente, @PathVariable long id, @RequestParam boolean accetta) {
        return inviti.rispondi(utente, id, accetta);
    }
}
