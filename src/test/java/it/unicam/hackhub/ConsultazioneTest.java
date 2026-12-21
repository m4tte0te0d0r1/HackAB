package it.unicam.hackhub;

import it.unicam.hackhub.eventi.*;
import it.unicam.hackhub.team.RuoloTeam;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConsultazioneTest extends Scenario {
    @Test
    void catalogoPubblicoEScadenze() {
        long id = evento("Hack", 3);
        assertEquals(1, eventi.aperti().size());
        assertTrue(eventi.dettaglio(id).annunci().isEmpty());
        assertThrows(Errore.class, () -> eventi.dettaglio(-1));
        clock.avanza(120);
        assertTrue(eventi.aperti().isEmpty());
        assertEquals(id, eventi.getEventiByStato(StatoHackathon.IN_CORSO).getFirst().id());
        assertTrue(eventi.getEventiByStato(StatoHackathon.CONCLUSO).isEmpty());
    }

    @Test
    void dettagliRiservatiAlloStaffConVerificaDiEventoTeamEConsegna() {
        long h = evento("Hack", 3);
        long a = team.crea(leader, "Ada").id();
        long b = team.crea(socio, "Grace").id();
        iscrizioni.iscrivi(leader, h);
        iscrizioni.iscrivi(socio, h);
        assertEquals(RuoloTeam.LEADER, iscrizioni.partecipante(mentore, h, a).membri().getFirst().ruolo());
        assertThrows(Errore.class, () -> iscrizioni.getTeamIscritti(leader, h));
        assertTrue(consegne.getSottomissioniTeam(giudice, h, a).isEmpty());
        clock.avanza(120);
        var id = consegne.invia(leader, h, link).id();
        assertEquals(id, consegne.getSottomissioniTeam(org, h, a).getFirst().id());
        assertThrows(Errore.class, () -> consegne.dettaglio(giudice, h, b, id));
        assertThrows(Errore.class, () -> consegne.dettaglio(socio, h, a, id));
        assertFalse(consegne.dettaglio(giudice, h, a, id).revisioneDisponibile());
        clock.avanza(3480);
        assertTrue(consegne.dettaglio(giudice, h, a, id).revisioneDisponibile());
        assertFalse(consegne.dettaglio(mentore, h, a, id).revisioneDisponibile());
    }

    @Test
    void ritiratiEsclusiERuoliLocaliAllEvento() {
        long h = evento("Hack", 3);
        long a = team.crea(leader, "Ada").id();
        iscrizioni.iscrivi(leader, h);
        iscrizioni.disiscrivi(leader, h);
        assertTrue(iscrizioni.getTeamIscritti(org, h).isEmpty());
        assertThrows(Errore.class, () -> iscrizioni.partecipante(org, h, a));
        assertThrows(Errore.class, () -> consegne.getSottomissioniTeam(giudice, h, a));
        long altro = eventi.crea(socio, new HackathonBuilder.Dati("Altro", "Regole", "Roma",
                ora.plusSeconds(60), ora.plusSeconds(120), ora.plusSeconds(3600),
                java.math.BigDecimal.TEN, 3, org, java.util.List.of(mentore), null)).id();
        assertThrows(Errore.class, () -> iscrizioni.getTeamIscritti(giudice, altro));
        assertEquals(TipoStaff.GIUDICE, utenti.ruoli(giudice).staff().getFirst().ruolo());
        assertEquals(RuoloTeam.LEADER, utenti.ruoli(leader).team().ruolo());
    }

    @Test
    void istanteDemoStabileDopoLaRiletturaDelleScadenze() {
        var orologio = new OrologioDemo(ora.plusNanos(999_999_900));
        var inizio = orologio.instant().plusSeconds(120);
        orologio.avanza(120);
        assertEquals(ora.plusMillis(120999), inizio);
        assertEquals(inizio, orologio.instant());
        assertEquals(inizio, inizio.truncatedTo(java.time.temporal.ChronoUnit.MICROS));
    }

}
