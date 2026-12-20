package it.unicam.hackhub.api;

import it.unicam.hackhub.eventi.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hackathon/{evento}")
class GestoreIscrizioni {
    private final IscrizioneService iscrizioni;

    GestoreIscrizioni(IscrizioneService iscrizioni) { this.iscrizioni = iscrizioni; }

    @PutMapping("/iscrizione")
    Iscrizione.Vista iscrivi(@Attore Long utente, @PathVariable long evento) {
        return iscrizioni.iscrivi(utente, evento);
    }

    @DeleteMapping("/iscrizione")
    Iscrizione.Vista ritira(@Attore Long utente, @PathVariable long evento) {
        return iscrizioni.disiscrivi(utente, evento);
    }
}
