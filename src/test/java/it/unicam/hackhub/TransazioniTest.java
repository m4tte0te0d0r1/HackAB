package it.unicam.hackhub;

import it.unicam.hackhub.eventi.*;
import it.unicam.hackhub.team.TeamService;
import it.unicam.hackhub.utenti.RepositoryUtente;
import it.unicam.hackhub.utenti.Utente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("demo")
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:transazioni")
class TransazioniTest {
    @Autowired HackathonService eventi;
    @Autowired IscrizioneService iscrizioni;
    @Autowired SottomissioniService consegne;
    @Autowired TeamService team;
    @Autowired RepositoryUtente utenti;
    @Autowired TransactionTemplate transazione;
    @Autowired OrologioDemo clock;
    @Autowired JdbcTemplate db;

    long org, giudice, leader, gruppo, gara;
    Sottomissione.Vista prima;

    private long utente() {
        String nome = UUID.randomUUID().toString();
        return utenti.salva(new Utente(nome, "Test", nome, nome + "@example.org", "hash")).id();
    }

    @BeforeEach
    void prepara() {
        long mentore = transazione.execute(status -> {
            org = utente();
            giudice = utente();
            leader = utente();
            return utente();
        });
        var ora = clock.instant();
        gara = eventi.crea(org, new HackathonBuilder.Dati("Gara " + org, "Regole", "Camerino",
                ora.plusSeconds(60), ora.plusSeconds(120), ora.plusSeconds(3600),
                BigDecimal.TEN, 3, giudice, List.of(mentore), null)).id();
        gruppo = team.crea(leader, "Team " + leader).id();
        iscrizioni.iscrivi(leader, gara);
        clock.avanza(120);
        prima = consegne.invia(leader, gara,
                new Sottomissione.Dati("Prima", TipoFormato.LINK, "https://example.org", null));
    }

    @Test
    void erroreDuranteInserimentoRipristinaVersionePrecedente() {
        db.execute("alter table sottomissione add constraint prova_rollback check (nome <> 'Seconda')");
        try {
            clock.avanza(1);
            var nuova = new Sottomissione.Dati("Seconda", TipoFormato.LINK, "https://example.org/v2", null);
            assertThrows(DataIntegrityViolationException.class, () -> consegne.invia(leader, gara, nuova));
            assertEquals(prima, consegne.propria(leader, gara));
        } finally {
            db.execute("alter table sottomissione drop constraint prova_rollback");
        }
    }

    @Test
    void dueConfermeConcorrentiRegistranoUnSoloGiudizio() throws Exception {
        clock.avanza(3480);
        var via = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> valuta(via, 7));
            var b = pool.submit(() -> valuta(via, 9));
            via.countDown();
            var primaRisposta = a.get(10, TimeUnit.SECONDS);
            var secondaRisposta = b.get(10, TimeUnit.SECONDS);
            assertNotEquals(primaRisposta.registrata(), secondaRisposta.registrata());
            assertEquals(primaRisposta.valutazione(), secondaRisposta.valutazione());
            assertEquals(primaRisposta.valutazione(), consegne.miaValutazione(leader, gara, prima.id()));
        }
    }

    private SottomissioniService.Revisione valuta(CountDownLatch via, int voto) throws InterruptedException {
        via.await();
        return consegne.valutaSottomissione(giudice, gara, gruppo, prima.id(), new Valutazione.Dati(voto, "Bene"));
    }
}
