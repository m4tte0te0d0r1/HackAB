package it.unicam.hackhub;

import it.unicam.hackhub.eventi.ProclamazioneService.Classifica;
import it.unicam.hackhub.eventi.Valutazione;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

import static it.unicam.hackhub.eventi.StatoHackathon.*;
import static org.junit.jupiter.api.Assertions.*;

class ProclamazioneTest extends Scenario {
    long gara, a, b;
    Valutazione.Dati dieci = new Valutazione.Dati(10, "Ottimo");

    @BeforeEach
    void prepara() {
        gara = evento("Gara", 3);
        a = team.crea(leader, "A").id();
        b = team.crea(socio, "B").id();
        iscrizioni.iscrivi(leader, gara);
        iscrizioni.iscrivi(socio, gara);
        clock.avanza(120);
    }

    @Test
    void spareggioSullaVersioneDefinitivaEConfermaUnaSolaVolta() {
        consegne.invia(leader, gara, link);
        clock.avanza(1);
        long seconda = consegne.invia(socio, gara, link).id();
        clock.avanza(1);
        long prima = consegne.invia(leader, gara, link).id();
        assertThrows(Errore.class, () -> eventi.classifica(org, gara));
        clock.avanza(3480);
        consegne.valutaSottomissione(giudice, gara, a, prima, dieci);
        assertThrows(Errore.class, () -> eventi.classifica(org, gara));
        consegne.valutaSottomissione(giudice, gara, b, seconda, dieci);
        var anteprima = eventi.classifica(org, gara);
        assertNull(anteprima.teamVincitoreId());
        assertEquals(b, anteprima.posizioni().getFirst().teamId());
        assertThrows(Errore.class, () -> eventi.classifica(giudice, gara));
        assertThrows(Errore.class, () -> eventi.proclamaTeamVincitore(mentore, gara, anteprima));
        var alterata = new Classifica(anteprima.posizioni().reversed(), null);
        assertThrows(Errore.class, () -> eventi.proclamaTeamVincitore(org, gara, alterata));
        assertEquals(IN_VALUTAZIONE, eventi.dettaglio(gara).stato());
        em.flush();
        em.clear();
        var finale = eventi.proclamaTeamVincitore(org, gara, anteprima);
        em.flush();
        em.clear();
        assertEquals(b, finale.teamVincitoreId());
        assertEquals(finale, eventi.classifica(org, gara));
        assertEquals(CONCLUSO, eventi.dettaglio(gara).stato());
        assertEquals(b, eventi.dettaglio(gara).teamVincitoreId());
        assertThrows(Errore.class, () -> eventi.proclamaTeamVincitore(org, gara, anteprima));
        assertThrows(Errore.class, () -> consegne.miaValutazione(leader, gara, prima));
    }

    @Test
    void stessoVotoEIstanteSospendonoIlPrimoPosto() {
        long prima = consegne.invia(leader, gara, link).id();
        long seconda = consegne.invia(socio, gara, link).id();
        clock.avanza(3480);
        consegne.valutaSottomissione(giudice, gara, a, prima, dieci);
        consegne.valutaSottomissione(giudice, gara, b, seconda, dieci);
        assertThrows(Errore.class, () -> eventi.classifica(org, gara));
        assertThrows(Errore.class, () -> eventi.proclamaTeamVincitore(org, gara, new Classifica(List.of(), null)));
        assertEquals(IN_VALUTAZIONE, eventi.dettaglio(gara).stato());
        assertNull(eventi.dettaglio(gara).teamVincitoreId());
    }

    @Test
    void vinceIlVotoMaggioreAncheSeConsegnatoDopo() {
        long prima = consegne.invia(leader, gara, link).id();
        clock.avanza(1);
        long seconda = consegne.invia(socio, gara, link).id();
        clock.avanza(3480);
        consegne.valutaSottomissione(giudice, gara, a, prima, new Valutazione.Dati(9, "Bene"));
        consegne.valutaSottomissione(giudice, gara, b, seconda, dieci);
        assertEquals(b, eventi.classifica(org, gara).posizioni().getFirst().teamId());
    }

    @Test
    void senzaConsegneRestaInValutazione() {
        clock.avanza(3480);
        assertThrows(Errore.class, () -> eventi.classifica(org, gara));
        assertEquals(IN_VALUTAZIONE, eventi.dettaglio(gara).stato());
    }
}
