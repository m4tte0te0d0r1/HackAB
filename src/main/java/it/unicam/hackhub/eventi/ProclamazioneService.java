package it.unicam.hackhub.eventi;

import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.CONFLITTO;

@Service
public class ProclamazioneService {
    private final RepositorySottomissione consegne;

    public ProclamazioneService(RepositorySottomissione consegne) {
        this.consegne = consegne;
    }

    public record Posizione(long teamId, String nomeTeam, int punteggio, Instant dataInvio, long ordineAcquisizione) {}
    public record Classifica(List<Posizione> posizioni, Long teamVincitoreId) {}

    private static final Comparator<Posizione> ORDINE = Comparator.comparingInt(Posizione::punteggio)
            .reversed().thenComparing(Posizione::dataInvio).thenComparingLong(Posizione::ordineAcquisizione);

    Classifica classifica(Hackathon h) {
        return calcola(h, consegne.ammesse(h));
    }

    private Classifica calcola(Hackathon h, List<Sottomissione> ammesse) {
        verifica(!ammesse.isEmpty(), CONFLITTO, "Nessuna consegna ammessa");
        var mancanti = ammesse.stream().filter(s -> !s.valutata() || s.valutazione().commento.isBlank())
                .map(s -> s.iscrizione.team.nome()).toList();
        verifica(mancanti.isEmpty(), CONFLITTO, "Consegne da valutare per i team " + String.join(", ", mancanti));
        var progressivi = new HashSet<Long>();
        for (var s : ammesse) {
            Long ordine = s.ordineAcquisizione();
            verifica(ordine != null && ordine > 0 && progressivi.add(ordine), CONFLITTO,
                    "Progressivo di acquisizione mancante o duplicato");
        }
        // Una sola versione per iscrizione, quindi la media coincide con il voto.
        var posizioni = ammesse.stream().map(s -> new Posizione(s.iscrizione.team.id(), s.iscrizione.team.nome(),
                s.valutazione().voto, s.dataInserimento(), s.ordineAcquisizione())).sorted(ORDINE).toList();
        return new Classifica(posizioni, h.vincitoreId());
    }

    Classifica conferma(Hackathon h, Classifica anteprima) {
        var ammesse = consegne.ammesse(h);
        var attuale = calcola(h, ammesse);
        verifica(attuale.equals(anteprima), CONFLITTO, "Classifica cambiata, richiedere una nuova anteprima");
        long primo = attuale.posizioni().getFirst().teamId();
        var vincitore = ammesse.stream().map(s -> s.iscrizione.team)
                .filter(t -> t.id() == primo).findFirst().orElseThrow();
        h.proclama(vincitore);
        return new Classifica(attuale.posizioni(), h.vincitoreId());
    }
}
