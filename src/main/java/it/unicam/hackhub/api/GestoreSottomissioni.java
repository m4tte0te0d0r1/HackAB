package it.unicam.hackhub.api;

import it.unicam.hackhub.eventi.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
class GestoreSottomissioni {
    private final SottomissioniService consegne;

    GestoreSottomissioni(SottomissioniService consegne) { this.consegne = consegne; }

    @GetMapping("/sottomissioni/formati")
    List<TipoFormato> formati() { return consegne.formati(); }

    @PutMapping("/hackathon/{evento}/sottomissione")
    Sottomissione.Vista invia(@Attore Long utente, @PathVariable long evento, @RequestBody Sottomissione.Dati dati) {
        return consegne.invia(utente, evento, dati);
    }

    @GetMapping("/hackathon/{evento}/sottomissione")
    Sottomissione.Vista propria(@Attore Long utente, @PathVariable long evento) {
        return consegne.propria(utente, evento);
    }
}
