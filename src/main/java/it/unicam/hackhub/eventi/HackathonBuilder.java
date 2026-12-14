package it.unicam.hackhub.eventi;

import it.unicam.hackhub.utenti.Utente;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.DATI;
import static it.unicam.hackhub.eventi.TipoStaff.*;

public class HackathonBuilder {
    public record Dati(String nome, String regolamento, String luogo, Instant scadenzaIscrizione,
                       Instant dataInizio, Instant dataFine, BigDecimal premio, int dimensioneMaxTeam,
                       long giudiceId, List<Long> mentori, Instant dataInizioValutazione) {}

    private final Hackathon evento = new Hackathon();

    public HackathonBuilder datiEvento(Dati dati, Instant ora) {
        evento.nome = testo(dati.nome(), 120);
        evento.luogo = testo(dati.luogo(), 200);
        evento.regolamento = testo(dati.regolamento(), 8000);
        verifica(dati.scadenzaIscrizione() != null && dati.dataInizio() != null && dati.dataFine() != null
                && ora.isBefore(dati.scadenzaIscrizione()) && !dati.scadenzaIscrizione().isAfter(dati.dataInizio())
                && dati.dataInizio().isBefore(dati.dataFine()), DATI, "Date di iscrizione, inizio e fine incoerenti");
        evento.scadenzaIscrizione = dati.scadenzaIscrizione();
        evento.dataInizio = dati.dataInizio();
        evento.dataFine = dati.dataFine();
        evento.dataInizioValutazione = dati.dataInizioValutazione() == null
                ? evento.dataFine : dati.dataInizioValutazione();
        verifica(!evento.dataInizioValutazione.isBefore(evento.dataFine),
                DATI, "La valutazione non può precedere la fine delle consegne");
        verifica(dati.premio() != null && dati.premio().signum() > 0 && dati.premio().scale() <= 2
                && dati.premio().precision() - dati.premio().scale() <= 17, DATI, "Premio in euro non valido");
        evento.premio = dati.premio();
        verifica(dati.dimensioneMaxTeam() > 0, DATI, "Capienza non valida");
        evento.dimensioneMaxTeam = dati.dimensioneMaxTeam();
        return this;
    }

    public HackathonBuilder staff(Utente organizzatore, Utente giudice, List<Utente> mentori) {
        verifica(evento.staff.isEmpty() && !mentori.isEmpty() && !organizzatore.equals(giudice),
                DATI, "Occorrono organizzatore, giudice e almeno un mentore distinti");
        evento.staff.add(new Ruolo(organizzatore, ORGANIZZATORE));
        evento.staff.add(new Ruolo(giudice, GIUDICE));
        for (Utente mentore : mentori) {
            verifica(!evento.nelloStaff(mentore.id()), DATI, "Ruoli sovrapposti");
            evento.staff.add(new Ruolo(mentore, MENTORE));
        }
        return this;
    }

    public Hackathon build() {
        verifica(evento.dimensioneMaxTeam > 0 && evento.staff.size() >= 3, DATI, "Evento incompleto");
        return evento;
    }
}
