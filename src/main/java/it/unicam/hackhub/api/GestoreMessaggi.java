package it.unicam.hackhub.api;

import it.unicam.hackhub.eventi.StaffService;
import it.unicam.hackhub.messaggi.MessaggioMapper;
import it.unicam.hackhub.messaggi.MessaggioService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api")
class GestoreMessaggi {
    private final MessaggioService messaggi;
    private final StaffService staff;

    GestoreMessaggi(MessaggioService messaggi, StaffService staff) {
        this.messaggi = messaggi;
        this.staff = staff;
    }

    @GetMapping("/hackathon/{evento}/colleghi")
    List<StaffService.Collega> colleghi(@Attore Long utente, @PathVariable long evento) {
        return staff.colleghi(utente, evento);
    }

    @PostMapping("/hackathon/{evento}/messaggi/team")
    @ResponseStatus(CREATED)
    MessaggioService.Esito inviaMessaggioTeam(@Attore Long utente, @PathVariable long evento,
                                             @RequestBody MessaggioService.Richiesta dati) {
        return messaggi.inviaMessaggioTeam(utente, evento, dati);
    }

    @PostMapping("/hackathon/{evento}/messaggi/staff")
    @ResponseStatus(CREATED)
    MessaggioService.Esito inviaMessaggioStaff(@Attore Long utente, @PathVariable long evento,
                                              @RequestBody MessaggioService.Richiesta dati) {
        return messaggi.inviaMessaggioStaff(utente, evento, dati);
    }

    @GetMapping("/messaggi")
    List<MessaggioMapper.Voce> ricevuti(@Attore Long utente) {
        return messaggi.getMessaggiRicevuti(utente);
    }

    @GetMapping("/messaggi/{id}")
    MessaggioMapper.Dettaglio dettaglio(@Attore Long utente, @PathVariable long id) {
        return messaggi.dettaglio(utente, id);
    }

    @GetMapping("/hackathon/{evento}/supporto/modulo")
    MessaggioService.Modulo modulo(@Attore Long utente, @PathVariable long evento) {
        return messaggi.preparaRichiestaSupporto(utente, evento);
    }

    @PostMapping("/hackathon/{evento}/supporto")
    @ResponseStatus(CREATED)
    MessaggioService.Esito inviaRichiestaSupporto(@Attore Long utente, @PathVariable long evento,
                                                 @RequestBody MessaggioService.Supporto dati) {
        return messaggi.inviaRichiestaSupporto(utente, evento, dati);
    }

    record InvioFallito(String errore, MessaggioService.Supporto bozza) {}

    @ExceptionHandler(MessaggioService.InvioFallito.class)
    @ResponseStatus(SERVICE_UNAVAILABLE)
    InvioFallito disservizio(MessaggioService.InvioFallito errore) {
        return new InvioFallito(errore.getMessage(), errore.bozza);
    }

    @GetMapping("/hackathon/{evento}/supporto")
    List<MessaggioMapper.Richiesta> richieste(@Attore Long utente, @PathVariable long evento) {
        return messaggi.getRichiesteSupporto(utente, evento);
    }

    @GetMapping("/hackathon/{evento}/supporto/{id}")
    MessaggioMapper.DettaglioSupporto richiesta(@Attore Long utente, @PathVariable long evento, @PathVariable long id) {
        return messaggi.richiesta(utente, evento, id);
    }

}
