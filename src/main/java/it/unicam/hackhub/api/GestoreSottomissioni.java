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

    @GetMapping("/hackathon/{evento}/partecipanti/{team}/sottomissioni")
    List<Sottomissione.Riepilogo> elenco(@Attore Long utente, @PathVariable long evento, @PathVariable long team) {
        return consegne.getSottomissioniTeam(utente, evento, team);
    }

    @GetMapping("/hackathon/{evento}/partecipanti/{team}/sottomissioni/{id}")
    SottomissioniService.Dettaglio dettaglio(@Attore Long utente, @PathVariable long evento,
                                            @PathVariable long team, @PathVariable long id) {
        return consegne.dettaglio(utente, evento, team, id);
    }

    @PutMapping("/hackathon/{evento}/sottomissione")
    Sottomissione.Vista invia(@Attore Long utente, @PathVariable long evento, @RequestBody Sottomissione.Dati dati) {
        return consegne.invia(utente, evento, dati);
    }

    @GetMapping("/hackathon/{evento}/sottomissione")
    Sottomissione.Vista propria(@Attore Long utente, @PathVariable long evento) {
        return consegne.propria(utente, evento);
    }

    @GetMapping("/hackathon/{evento}/sottomissioni")
    List<Sottomissione.Riepilogo> elenco(@Attore Long utente, @PathVariable long evento) {
        return consegne.elenco(utente, evento);
    }

    private static final String VALUTAZIONE =
            "/hackathon/{evento}/partecipanti/{team}/sottomissioni/{id}/valutazione";

    @PostMapping(VALUTAZIONE + "/anteprima")
    SottomissioniService.Revisione anteprima(@Attore Long utente, @PathVariable long evento,
            @PathVariable long team, @PathVariable long id, @RequestBody Valutazione.Dati dati) {
        return consegne.anteprima(utente, evento, team, id, dati);
    }

    @PostMapping(VALUTAZIONE)
    SottomissioniService.Revisione valuta(@Attore Long utente, @PathVariable long evento,
            @PathVariable long team, @PathVariable long id, @RequestBody Valutazione.Dati dati) {
        return consegne.valutaSottomissione(utente, evento, team, id, dati);
    }

    @GetMapping("/hackathon/{evento}/sottomissioni/{id}/valutazione")
    ValutazioneMapper.Vista miaValutazione(@Attore Long utente, @PathVariable long evento, @PathVariable long id) {
        return consegne.miaValutazione(utente, evento, id);
    }

}
