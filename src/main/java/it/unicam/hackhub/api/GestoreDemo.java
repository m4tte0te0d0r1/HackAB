package it.unicam.hackhub.api;

import it.unicam.hackhub.OrologioDemo;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;

@Profile("demo")
@RestController
@RequestMapping("/api/demo/orologio")
class GestoreDemo {
    private final OrologioDemo clock;

    GestoreDemo(OrologioDemo clock) { this.clock = clock; }

    record Ora(Instant ora) {}

    @GetMapping
    Ora ora() { return new Ora(clock.instant()); }

    @PostMapping
    Ora avanza(@RequestParam long secondi) {
        clock.avanza(secondi);
        return ora();
    }
}
