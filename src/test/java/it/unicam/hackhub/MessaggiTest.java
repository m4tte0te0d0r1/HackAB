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
import java.time.Clock;
import java.util.List;
import java.util.UUID;

import static it.unicam.hackhub.messaggi.MessaggioDispatcher.Esito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:messaggi", "spring.jpa.hibernate.ddl-auto=create-drop"})
class MessaggiTest {
    @Autowired MessaggioService messaggi;
    @Autowired RepositoryUtente utenti;
    @Autowired TeamService team;
    @Autowired InvitoService inviti;
    @Autowired HackathonService eventi;
    @Autowired IscrizioneService iscrizioni;
    @Autowired TransactionTemplate transazione;
    @Autowired Clock clock;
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
}
