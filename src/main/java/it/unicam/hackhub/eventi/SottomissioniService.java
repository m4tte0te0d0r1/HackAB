package it.unicam.hackhub.eventi;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import it.unicam.hackhub.Errore;
import it.unicam.hackhub.team.TeamService;
import java.time.Clock;
import java.util.List;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.*;

@Service
@Transactional
public class SottomissioniService {
    private final RepositoryHackathon eventi;
    private final IscrizioneService iscrizioni;
    private final TeamService teams;
    private final RepositorySottomissione consegne;
    private final RepositoryValutazione valutazioni;
    private final Clock clock;
    private final List<SottomissioneValidator> validatori = List.of(new LinkValidator(), new FileValidator());

    public SottomissioniService(RepositoryHackathon eventi, IscrizioneService iscrizioni, TeamService teams,
                                RepositorySottomissione consegne, RepositoryValutazione valutazioni, Clock clock) {
        this.eventi = eventi;
        this.iscrizioni = iscrizioni;
        this.teams = teams;
        this.consegne = consegne;
        this.valutazioni = valutazioni;
        this.clock = clock;
    }

    public List<TipoFormato> formati() {
        return java.util.Arrays.stream(TipoFormato.values())
                .filter(formato -> validatori.stream().anyMatch(v -> v.supports(formato))).toList();
    }

    public Sottomissione.Vista invia(long utente, long evento, Sottomissione.Dati dati) {
        var h = eventi.perModifica(evento);
        var ora = clock.instant();
        verifica(h.stato(ora) == StatoHackathon.IN_CORSO && ora.isBefore(h.fine()), CONFLITTO, "Consegne chiuse");
        var i = iscrizioni.attiva(teams.di(utente, false).id(), evento);
        validatori.stream().filter(v -> v.supports(dati.formato())).findFirst()
                .orElseThrow(() -> new Errore(DATI, "Formato richiesto")).validate(dati);
        var s = consegne.per(i).orElseGet(() -> new Sottomissione(i));
        s.aggiorna(dati, ora);
        if (s.id() == null) consegne.salva(s);
        return s.vista();
    }

    public List<Sottomissione.Riepilogo> elenco(long utente, long evento) {
        var h = eventi.trova(evento);
        h.richiediStaff(utente);
        boolean giudice = h.giudice(utente);
        return consegne.ammesse(h).stream().map(s -> s.riepilogo(giudice)).toList();
    }

    public List<Sottomissione.Riepilogo> getSottomissioniTeam(long utente, long evento, long team) {
        var h = eventi.trova(evento);
        h.richiediStaff(utente);
        var iscrizione = iscrizioni.attiva(team, evento);
        return consegne.per(iscrizione).stream().map(s -> s.riepilogo(h.giudice(utente))).toList();
    }

    public record Dettaglio(Sottomissione.Vista consegna, boolean revisioneDisponibile,
                             ValutazioneMapper.Vista valutazione) {}

    public Dettaglio dettaglio(long utente, long evento, long team, long id) {
        var h = eventi.trova(evento);
        h.richiediStaff(utente);
        var s = seleziona(h, team, id);
        boolean giudice = h.giudice(utente);
        boolean revisione = giudice && h.stato(clock.instant()) == StatoHackathon.IN_VALUTAZIONE && !s.valutata();
        return new Dettaglio(s.vista(), revisione,
                giudice && s.valutata() ? ValutazioneMapper.vista(s.valutazione()) : null);
    }

    private Sottomissione seleziona(Hackathon h, long team, long id) {
        return consegne.per(iscrizioni.attiva(team, h.id()))
                .filter(s -> s.id() == id && !s.dataInserimento().isBefore(h.dataInizio)
                        && s.dataInserimento().isBefore(h.fine()))
                .orElseThrow(() -> new Errore(ASSENTE, "Consegna non presente per questo team"));
    }

    private void richiediValutazione(Hackathon h) {
        verifica(h.stato(clock.instant()) == StatoHackathon.IN_VALUTAZIONE,
                CONFLITTO, "Evento fuori dalla fase di valutazione");
    }

    private Sottomissione daRivedere(Hackathon h, long utente, long team, long id) {
        h.richiedi(utente, TipoStaff.GIUDICE);
        richiediValutazione(h);
        return seleziona(h, team, id);
    }

    public record Revisione(Valutazione.Dati anteprima, ValutazioneMapper.Vista valutazione,
                             boolean registrata, long daValutare) {}

    public Revisione anteprima(long utente, long evento, long team, long id, Valutazione.Dati dati) {
        var h = eventi.trova(evento);
        var s = daRivedere(h, utente, team, id);
        return riepilogo(h, s, dati, false);
    }

    public Revisione valutaSottomissione(long utente, long evento, long team, long id, Valutazione.Dati dati) {
        var h = eventi.perModifica(evento);
        var s = daRivedere(h, utente, team, id);
        boolean nuova = !s.valutata();
        if (nuova) valutazioni.salva(s.valuta(dati, clock.instant()));
        return riepilogo(h, s, dati, nuova);
    }

    private Revisione riepilogo(Hackathon h, Sottomissione s, Valutazione.Dati dati, boolean registrata) {
        long mancanti = consegne.ammesse(h).stream().filter(c -> !c.valutata()).count();
        return s.valutata()
                ? new Revisione(null, ValutazioneMapper.vista(s.valutazione()), registrata, mancanti)
                : new Revisione(dati, null, false, mancanti);
    }

    public ValutazioneMapper.Vista miaValutazione(long utente, long evento, long id) {
        var h = eventi.trova(evento);
        richiediValutazione(h);
        var s = seleziona(h, teams.di(utente, false).id(), id);
        verifica(s.valutata(), ASSENTE, "La consegna non è ancora stata valutata");
        return ValutazioneMapper.vista(s.valutazione());
    }

    public Sottomissione.Vista propria(long utente, long evento) {
        var i = iscrizioni.attiva(teams.di(utente, false).id(), evento);
        return consegne.per(i).orElseThrow(() -> new Errore(ASSENTE, "Nessuna consegna")).vista();
    }
}
