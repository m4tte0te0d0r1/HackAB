package it.unicam.hackhub;

import it.unicam.hackhub.eventi.*;
import it.unicam.hackhub.utenti.AuthService;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PartecipazioneTest extends Scenario {
    @Test
    void autenticazione() {
        AuthService auth = new AuthService(utenti);
        var dati = new AuthService.Registrazione("Alba", "Rossi", "alba", "Alba@example.org", "password-test");
        var u = auth.registra(dati);
        assertEquals(u, auth.login(new AuthService.Credenziali("alba@example.org", dati.password())));
        assertThrows(Errore.class, () -> auth.registra(dati));
        assertThrows(Errore.class, () -> auth.login(new AuthService.Credenziali(dati.email(), "password-errata")));
    }

    @Test
    void limiteAncheDopoIscrizioneEDivietoSovrapposizioni() {
        team.crea(leader, "Ada");
        long invito = inviti.invita(leader, socio).id();
        long uno = evento("Uno", 1);
        long due = evento("Due", 3);
        iscrizioni.iscrivi(leader, uno);
        assertThrows(Errore.class, () -> inviti.rispondi(socio, invito, true));
        assertThrows(Errore.class, () -> iscrizioni.iscrivi(leader, due));
        iscrizioni.disiscrivi(leader, uno);
        inviti.rispondi(socio, invito, true);
        assertThrows(Errore.class, () -> iscrizioni.iscrivi(leader, uno));
        assertThrows(Errore.class, () -> iscrizioni.iscrivi(socio, due));
        iscrizioni.iscrivi(leader, due);
        var staff = new StaffService(new RepositoryHackathon(em), new RepositoryIscrizione(em), utenti, clock);
        assertThrows(Errore.class, () -> staff.aggiungiMentori(org, due, List.of(socio)));
    }

    @Test
    void consegnaAggiornabileSoloDuranteLaGara() {
        team.crea(leader, "Ada");
        long h = evento("Uno", 3);
        iscrizioni.iscrivi(leader, h);
        assertThrows(Errore.class, () -> consegne.invia(leader, h, link));
        clock.avanza(120);
        var prima = consegne.invia(leader, h, link);
        var pdf = new Sottomissione.Dati("Relazione", TipoFormato.PDF, null, "%PDF-1.7".getBytes());
        assertEquals(prima.id(), consegne.invia(leader, h, pdf).id());
        em.flush();
        em.clear();
        assertArrayEquals(pdf.file(), consegne.propria(leader, h).dati().file());
        assertThrows(Errore.class, () -> consegne.propria(socio, h));
        clock.avanza(3480);
        assertThrows(Errore.class, () -> consegne.invia(leader, h, link));
    }

    @Test
    void scadenzaChiudeElencoEIscrizione() {
        team.crea(leader, "Ada");
        long h = evento("Sfida", 3);
        assertEquals(h, eventi.aperti().getFirst().id());
        clock.avanza(60);
        assertTrue(eventi.aperti().isEmpty());
        assertThrows(Errore.class, () -> iscrizioni.iscrivi(leader, h));
    }

    @Test
    void laConsegnaRimaneVisibileSoloAlProprioTeam() {
        team.crea(leader, "Ada");
        team.crea(socio, "Grace");
        long h = evento("Sfida", 3);
        iscrizioni.iscrivi(leader, h);
        iscrizioni.iscrivi(socio, h);
        clock.avanza(120);
        consegne.invia(leader, h, link);
        var errore = assertThrows(Errore.class, () -> consegne.propria(socio, h));
        assertEquals(Errore.Tipo.ASSENTE, errore.tipo);
        assertEquals(link, consegne.propria(leader, h).dati());
    }

    @Test
    void validatoriRespingonoContenutiIncompatibili() {
        assertThrows(Errore.class, () -> new FileValidator().validate(
                new Sottomissione.Dati("test", TipoFormato.ZIP, null, "altro".getBytes())));
        assertThrows(Errore.class, () -> new LinkValidator().validate(
                new Sottomissione.Dati("test", TipoFormato.LINK, "file:///test", null)));
    }
}
