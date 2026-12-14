package it.unicam.hackhub;

import it.unicam.hackhub.eventi.*;
import it.unicam.hackhub.team.*;
import it.unicam.hackhub.utenti.*;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;

class Scenario {
    static SessionFactory factory;
    EntityManager em;
    RepositoryUtente utenti;
    TeamService team;
    InvitoService inviti;
    HackathonService eventi;
    long org, giudice, mentore, leader, socio;
    final Instant ora = Instant.parse("2030-01-01T10:00:00Z");
    Clock clock = Clock.fixed(ora, ZoneOffset.UTC);

    @BeforeAll
    static void db() {
        Configuration config = new Configuration()
                .setProperty("hibernate.connection.url", "jdbc:h2:mem:hackhub")
                .setProperty("hibernate.hbm2ddl.auto", "create-drop");
        for (Class<?> tipo : List.of(Utente.class, Team.class, MembroTeam.class, Invito.class, Hackathon.class))
            config.addAnnotatedClass(tipo);
        factory = config.buildSessionFactory();
    }

    @BeforeEach
    void inizia() {
        em = factory.createEntityManager();
        em.getTransaction().begin();
        utenti = new RepositoryUtente(em);
        team = new TeamService(new RepositoryTeam(em), utenti);
        inviti = new InvitoService(new RepositoryInvito(em), utenti, team);
        eventi = new HackathonService(new RepositoryHackathon(em), utenti, clock);
        org = utente("org");
        giudice = utente("giudice");
        mentore = utente("mentore");
        leader = utente("leader");
        socio = utente("socio");
    }

    long utente(String nome) {
        return utenti.salva(new Utente(nome, "Test", nome, nome + "@example.org", "hash")).id();
    }

    long evento(String nome, int max) {
        return eventi.crea(org, new HackathonBuilder.Dati(nome, "Regole", "Camerino",
                ora.plusSeconds(60), ora.plusSeconds(120), ora.plusSeconds(3600),
                new BigDecimal("500.00"), max, giudice, List.of(mentore), ora.plusSeconds(3600))).id();
    }

    @AfterEach
    void annulla() {
        em.getTransaction().rollback();
        em.close();
    }

    @AfterAll
    static void chiudi() { factory.close(); }
}
