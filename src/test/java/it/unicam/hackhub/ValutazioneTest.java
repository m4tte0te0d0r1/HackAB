package it.unicam.hackhub;

import it.unicam.hackhub.eventi.Valutazione;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValutazioneTest extends Scenario {
    long gara, gruppo, id, altra;
    Valutazione.Dati dati = new Valutazione.Dati(0, "  Mancano i requisiti  ");

    @BeforeEach
    void prepara() {
        gara = evento("Gara", 3);
        gruppo = team.crea(leader, "A").id();
        team.crea(socio, "B");
        iscrizioni.iscrivi(leader, gara);
        iscrizioni.iscrivi(socio, gara);
        clock.avanza(120);
        id = consegne.invia(leader, gara, link).id();
        altra = consegne.invia(socio, gara, link).id();
    }

    @Test
    void anteprimaEConfermaUnaSolaVolta() {
        assertThrows(Errore.class, () -> consegne.valutaSottomissione(giudice, gara, gruppo, id, dati));
        clock.avanza(3480);
        var bozza = consegne.anteprima(giudice, gara, gruppo, id, dati);
        assertEquals(dati, bozza.anteprima());
        assertEquals(2, bozza.daValutare());
        assertFalse(bozza.registrata());
        assertThrows(Errore.class, () -> consegne.miaValutazione(leader, gara, id));
        var prima = consegne.valutaSottomissione(giudice, gara, gruppo, id, dati);
        assertTrue(prima.registrata());
        assertEquals(1, prima.daValutare());
        em.flush();
        em.clear();
        var ripetuta = consegne.valutaSottomissione(giudice, gara, gruppo, id, new Valutazione.Dati(10, "Altro"));
        assertFalse(ripetuta.registrata());
        assertEquals(prima.valutazione(), ripetuta.valutazione());
        var voto = consegne.miaValutazione(leader, gara, id);
        assertEquals(0, voto.voto());
        assertEquals("Mancano i requisiti", voto.commento());
        assertEquals(clock.instant(), voto.dataValutazione());
        assertFalse(consegne.dettaglio(giudice, gara, gruppo, id).revisioneDisponibile());
        assertEquals(voto, consegne.dettaglio(giudice, gara, gruppo, id).valutazione());
        assertNull(consegne.dettaglio(mentore, gara, gruppo, id).valutazione());
        assertTrue(consegne.elenco(giudice, gara).getFirst().valutata());
        assertNull(consegne.elenco(org, gara).getFirst().valutata());
    }

    @Test
    void verificaGiudiceEAppartenenzaDellaConsegna() {
        clock.avanza(3480);
        assertThrows(Errore.class, () -> consegne.valutaSottomissione(org, gara, gruppo, id, dati));
        assertThrows(Errore.class, () -> consegne.anteprima(mentore, gara, gruppo, id, dati));
        assertThrows(Errore.class, () -> consegne.valutaSottomissione(giudice, gara, gruppo, altra, dati));
        consegne.valutaSottomissione(giudice, gara, gruppo, id, dati);
        assertThrows(Errore.class, () -> consegne.miaValutazione(socio, gara, id));
        assertThrows(Errore.class, () -> consegne.miaValutazione(org, gara, id));
    }

    @Test
    void richiedeVotoNelRangeECommento() {
        assertThrows(Errore.class, () -> new Valutazione.Dati(-1, "Test"));
        assertThrows(Errore.class, () -> new Valutazione.Dati(11, "Test"));
        assertThrows(Errore.class, () -> new Valutazione.Dati(null, "Test"));
        assertThrows(Errore.class, () -> new Valutazione.Dati(10, " "));
    }
}
