package it.unicam.hackhub.api;

import it.unicam.hackhub.Errore;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
class ErroriApi {
    record Messaggio(String errore) {}

    @ExceptionHandler(Errore.class)
    ResponseEntity<Messaggio> dominio(Errore errore) {
        int codice = switch (errore.tipo) {
            case DATI -> 400;
            case ACCESSO -> 401;
            case VIETATO -> 403;
            case ASSENTE -> 404;
            case CONFLITTO -> 409;
        };
        return ResponseEntity.status(codice).body(new Messaggio(errore.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Messaggio> json() {
        return ResponseEntity.badRequest().body(new Messaggio("JSON o formato dei dati non valido"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Messaggio> conflitto() {
        return ResponseEntity.status(409).body(new Messaggio("Conflitto con i dati già presenti"));
    }
}
