package it.unicam.hackhub;

import it.unicam.hackhub.eventi.*;
import it.unicam.hackhub.team.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FormazioneTest extends Scenario {
    @Test
    void invitiRiservatiAlLeaderEDestinatario() {
        team.crea(leader, "Ada");
        long id = inviti.invita(leader, socio).id();
        assertThrows(Errore.class, () -> inviti.invita(leader, socio));
        assertThrows(Errore.class, () -> inviti.rispondi(org, id, true));
        assertEquals(StatoInvito.ACCETTATO, inviti.rispondi(socio, id, true).stato());
        em.flush();
        em.clear();
        assertEquals(2, team.di(socio, false).utenti().size());
        assertThrows(Errore.class, () -> team.crea(socio, "Altro"));
        assertThrows(Errore.class, () -> inviti.invita(socio, org));
        assertTrue(inviti.ricevuti(socio).isEmpty());
    }

    @Test
    void rifiutoNonCreaAppartenenza() {
        team.crea(leader, "Ada");
        long id = inviti.invita(leader, socio).id();
        inviti.rispondi(socio, id, false);
        assertThrows(Errore.class, () -> inviti.rispondi(socio, id, true));
        assertEquals(RuoloTeam.LEADER, team.crea(socio, "Grace").membri().getFirst().ruolo());
    }

    @Test
    void statiEStaffSonoSpecificiDellEvento() {
        long id = evento("Hack", 3);
        em.flush();
        em.clear();
        var h = new RepositoryHackathon(em).trova(id);
        h.richiedi(giudice, TipoStaff.GIUDICE);
        assertThrows(Errore.class, () -> h.richiedi(leader, TipoStaff.MENTORE));
        assertEquals(StatoHackathon.IN_ISCRIZIONE, h.stato(ora));
        assertFalse(h.aperto(ora.plusSeconds(60)));
        assertEquals(StatoHackathon.IN_CORSO, h.stato(ora.plusSeconds(120)));
        assertEquals(StatoHackathon.IN_VALUTAZIONE, h.stato(ora.plusSeconds(3600)));
        assertThrows(Errore.class, () -> evento("hack", 3));
        assertThrows(Errore.class, () -> evento("altro", 0));
    }
}
