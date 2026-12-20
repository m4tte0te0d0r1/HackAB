package it.unicam.hackhub;

import it.unicam.hackhub.eventi.*;
import it.unicam.hackhub.messaggi.*;
import it.unicam.hackhub.team.*;
import it.unicam.hackhub.utenti.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.math.BigDecimal;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.dao.DataAccessResourceFailureException;
import java.util.List;
import java.util.UUID;

import static it.unicam.hackhub.messaggi.MessaggioDispatcher.Esito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ActiveProfiles("demo")
@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:messaggi", "spring.jpa.hibernate.ddl-auto=create-drop"})
class MessaggiTest {
    @Autowired MessaggioService messaggi;
    @Autowired RepositoryUtente utenti;
    @Autowired TeamService team;
    @Autowired InvitoService inviti;
    @Autowired HackathonService eventi;
    @Autowired IscrizioneService iscrizioni;
    @Autowired TransactionTemplate transazione;
    @Autowired OrologioDemo clock;
    @MockitoSpyBean MessaggioRepository repository;
    @MockitoBean MessaggioObserver observer;

    long org, giudice, mentore, leader, socio, gruppo, h;

    private long utente() {
        var nome = UUID.randomUUID().toString();
        return utenti.salva(new Utente(nome, "Test", nome, nome + "@example.org", "hash")).id();
    }

    @BeforeEach
    void creaGara() {
        transazione.executeWithoutResult(status -> {
            org = utente();
            giudice = utente();
            mentore = utente();
            leader = utente();
            socio = utente();
        });
        var ora = clock.instant();
        h = eventi.crea(org, new HackathonBuilder.Dati("Gara " + org, "Regole", "Camerino",
                ora.plusSeconds(60), ora.plusSeconds(120), ora.plusSeconds(3600),
                BigDecimal.TEN, 3, giudice, List.of(mentore), null)).id();
        gruppo = team.crea(leader, "Team " + leader).id();
        inviti.rispondi(socio, inviti.invita(leader, socio).id(), true);
        iscrizioni.iscrivi(leader, h);
    }

    @Test
    void unUnicoMessaggioRestaNelleCaselleAncheSeUnaMailFallisce() {
        doAnswer(call -> {
            assertFalse(TransactionSynchronizationManager.isActualTransactionActive());
            Utente destinatario = call.getArgument(1);
            if (destinatario.id() == leader) throw new IllegalStateException("SMTP indisponibile");
            return null;
        }).when(observer).onMessaggio(any(), any());
        var dati = new MessaggioService.Richiesta(List.of(gruppo, gruppo), "  Avviso  ");
        var esito = messaggi.inviaMessaggioTeam(org, h, dati);
        assertEquals(PARZIALI, esito.notifiche());
        assertEquals(List.of(leader, socio), esito.destinatari());
        verify(observer, times(2)).onMessaggio(any(), any());
        assertEquals(1, messaggi.getMessaggiRicevuti(leader).size());
        assertEquals("Avviso", messaggi.dettaglio(socio, esito.id()).contenuto());
        assertEquals(esito.id(), messaggi.getMessaggiRicevuti(leader).getFirst().id());
        assertTrue(messaggi.getMessaggiRicevuti(org).isEmpty());
        assertEquals(Errore.Tipo.ASSENTE, assertThrows(Errore.class,
                () -> messaggi.dettaglio(giudice, esito.id())).tipo);
    }

    @Test
    void soloOrganizzatoreVersoTeamAttiviETestoObbligatorio() {
        var dati = new MessaggioService.Richiesta(List.of(gruppo), "Avviso");
        assertThrows(Errore.class, () -> messaggi.inviaMessaggioTeam(mentore, h, dati));
        assertThrows(Errore.class, () -> messaggi.inviaMessaggioTeam(org, h,
                new MessaggioService.Richiesta(List.of(gruppo), "   ")));
        iscrizioni.disiscrivi(leader, h);
        assertThrows(Errore.class, () -> messaggi.inviaMessaggioTeam(org, h, dati));
        verifyNoInteractions(observer);
        assertTrue(messaggi.getMessaggiRicevuti(leader).isEmpty());
    }

    @Test
    void colleghiDistintiSenzaMittenteEInviiOrdinati() {
        var dati = new MessaggioService.Richiesta(List.of(mentore, giudice, giudice), "Riunione");
        var primo = messaggi.inviaMessaggioStaff(mentore, h, dati);
        assertEquals(INVIATE, primo.notifiche());
        assertEquals(List.of(giudice), primo.destinatari());
        doThrow(new IllegalStateException()).when(observer).onMessaggio(any(), any());
        var secondo = messaggi.inviaMessaggioStaff(org, h,
                new MessaggioService.Richiesta(List.of(giudice), "Aggiornamento"));
        assertEquals(FALLITE, secondo.notifiche());
        var voci = messaggi.getMessaggiRicevuti(giudice);
        assertEquals(List.of(secondo.id(), primo.id()), voci.stream().map(MessaggioMapper.Voce::id).toList());
        assertTrue(messaggi.getMessaggiRicevuti(mentore).isEmpty());
    }

    @Test
    void nessunInvioParzialeSeUnDestinatarioNonHaUnIncarico() {
        var dati = new MessaggioService.Richiesta(List.of(giudice, leader), "Riunione");
        assertThrows(Errore.class, () -> messaggi.inviaMessaggioStaff(org, h, dati));
        assertThrows(Errore.class, () -> messaggi.inviaMessaggioStaff(leader, h, dati));
        assertThrows(Errore.class, () -> messaggi.inviaMessaggioStaff(org, h,
                new MessaggioService.Richiesta(List.of(org), "Riunione")));
        verifyNoInteractions(observer);
        assertTrue(messaggi.getMessaggiRicevuti(giudice).isEmpty());
    }

    @Test
    void supportoRiservatoAlMentoreAncheSeLaMailFallisce() {
        var dati = new MessaggioService.Supporto("  Aiuto  ", "  Testo riservato  ");
        assertThrows(Errore.class, () -> messaggi.inviaRichiestaSupporto(leader, h, dati));
        var altro = eventi.crea(org, new HackathonBuilder.Dati("Altro " + org, "Regole", "Camerino",
                clock.instant().plusSeconds(60), clock.instant().plusSeconds(120), clock.instant().plusSeconds(3600),
                BigDecimal.TEN, 3, giudice, List.of(mentore), null)).id();
        clock.avanza(120);
        assertEquals(gruppo, messaggi.preparaRichiestaSupporto(socio, h).teamId());
        assertThrows(Errore.class, () -> messaggi.inviaRichiestaSupporto(leader, altro, dati));
        assertThrows(Errore.class, () -> new MessaggioService.Supporto(" ", "Testo"));
        assertThrows(Errore.class, () -> new MessaggioService.Supporto("Oggetto", " "));
        assertTrue(messaggi.getRichiesteSupporto(mentore, h).isEmpty());
        doThrow(new IllegalStateException()).when(observer).onMessaggio(any(), any());
        var primo = messaggi.inviaRichiestaSupporto(socio, h, dati);
        assertEquals(FALLITE, primo.notifiche());
        assertEquals(List.of(mentore), primo.destinatari());
        assertTrue(messaggi.getMessaggiRicevuti(mentore).isEmpty());
        assertThrows(Errore.class, () -> messaggi.dettaglio(mentore, primo.id()));
        assertThrows(Errore.class, () -> messaggi.richiesta(giudice, h, primo.id()));
        assertThrows(Errore.class, () -> messaggi.richiesta(mentore, altro, primo.id()));
        var dettaglio = messaggi.richiesta(mentore, h, primo.id());
        assertEquals("Testo riservato", dettaglio.contenuto());
        assertEquals("Aiuto", dettaglio.richiesta().oggetto());
        assertEquals("APERTA", dettaglio.richiesta().stato());
        assertEquals(gruppo, dettaglio.richiesta().teamId());
        assertEquals(dettaglio, messaggi.richiesta(mentore, h, primo.id()));
        clock.avanza(1);
        var secondo = messaggi.inviaRichiestaSupporto(leader, h, dati);
        assertEquals(List.of(secondo.id(), primo.id()), messaggi.getRichiesteSupporto(mentore, h)
                .stream().map(MessaggioMapper.Richiesta::id).toList());
        verify(observer, times(2)).onMessaggio(any(), any());
        clock.avanza(3600);
        assertThrows(Errore.class, () -> messaggi.getRichiesteSupporto(mentore, h));
        assertThrows(Errore.class, () -> messaggi.richiesta(mentore, h, primo.id()));
        assertThrows(Errore.class, () -> messaggi.inviaRichiestaSupporto(socio, h, dati));
    }

    @Test
    void salvataggioFallitoRestituisceLaBozzaEAvvisaSoloOrganizzatore() {
        clock.avanza(120);
        var dati = new MessaggioService.Supporto("Riservato", "Problema privato");
        doThrow(new DataAccessResourceFailureException("Errore di scrittura")).when(repository).salva(any());
        var errore = assertThrows(MessaggioService.InvioFallito.class,
                () -> messaggi.inviaRichiestaSupporto(leader, h, dati));
        assertEquals(dati, errore.bozza);
        verify(observer).onDisservizio(eq("Gara " + org), argThat(u -> u.id() == org));
        verify(observer, never()).onMessaggio(any(), any());
        assertTrue(messaggi.getRichiesteSupporto(mentore, h).isEmpty());
    }

}
