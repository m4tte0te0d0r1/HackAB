# Stato della progettazione

La copia di [HackAB.vpp](../VisualParadigm/HackAB.vpp) nel ramo di sviluppo coincide con la revisione `783c8e2` del collega. I riferimenti sono il diagramma delle classi di progetto della seconda iterazione e le sequenze IT1 aggiornate e IT2.

## Corrispondenza tra modello e codice

Le classi sono in [it.unicam.hackhub](../src/main/java/it/unicam/hackhub). I controller `Gestore*` nel package `api` ricevono le richieste. I servizi applicano le regole e i repository usano JPA. Le operazioni di mapping semplici sono raccolte nei metodi `vista()` e `profilo()`. `RepositoryTeam` gestisce anche la persistenza di `MembroTeam` tramite la relazione JPA.

| Modello | Codice | Test o cartella Postman |
| --- | --- | --- |
| IT1 · Creazione team | `GestoreTeam`, `TeamService`, `Team`, `MembroTeam` | `FormazioneTest`, 02 |
| IT1 · Creazione e ricezione inviti | `GestoreInviti`, `InvitoService`, `RepositoryInvito` | `FormazioneTest`, 02 |
| IT1 · Creazione hackathon | `GestoreHackathon`, `HackathonService`, `HackathonBuilder`, `Ruolo` | `FormazioneTest`, 03 |
| IT2 · Registrazione e login nel diagramma di progetto | `GestoreAutenticazione`, `AuthService`, `UtenteService` | `ApiTest`, 01 |
| IT2 · Aggiunta mentori | `GestoreHackathon`, `StaffService` | `PartecipazioneTest`, 03 |
| IT2 · Iscrizione e disiscrizione | `GestoreIscrizioni`, `IscrizioneService`, `RepositoryIscrizione` | `PartecipazioneTest`, 03 |
| IT2 · Invio e visualizzazione delle proprie sottomissioni | `GestoreSottomissioni`, `SottomissioniService`, `RepositorySottomissione` | `PartecipazioneTest`, 04 |

**Builder**. `HackathonBuilder` raccoglie dati dell'evento, organizzatore, giudice e mentori prima di costruire un evento valido.

**Strategy**. `SottomissioniService` seleziona un `SottomissioneValidator` tramite `supports`. `LinkValidator` controlla l'URI, `FileValidator` verifica la dimensione e la firma iniziale dei file.

## Decisioni e punti da allineare

- **Leader**. La prima versione consentiva gli inviti ai membri del team. IT2 introduce `RuoloTeam` e riserva al leader inviti, iscrizione e ritiro. Ogni membro può inviare la consegna.
- **Accesso**. Il diagramma di progetto IT2 include `AuthService.register` e `login`. L'autenticazione serve alle sequenze già implementate. La consultazione anonima degli eventi compare nei flussi della bozza successiva. In IT2 l'elenco serve alla scelta dell'evento a cui iscriversi.
- **Ritiro**. La descrizione del caso d'uso suggerisce che tutti tornino utenti. La sequenza aggiorna solo `Iscrizione`. Il codice segue la sequenza, conservando il team. Conviene uniformare la postcondizione nel VPP e usare `ISCRITTO` anche dove la sequenza riporta `ATTIVA`.
- **Scadenze**. La consegna è possibile da `dataInizio` inclusa a `dataFine` esclusa. Se omessa, `dataInizioValutazione` coincide con `dataFine`. La scelta di posticiparla non proroga la consegna.
- **Sottomissioni**. Il diagramma di lettura parla di lista. La traccia prevede l'aggiornamento della consegna. L'API restituisce la versione corrente per coppia team ed evento. Una nuova PUT sulla stessa risorsa la sostituisce. Da concordare nel VPP l'eventuale necessità di uno storico.

## Prossimo avanzamento

1. Recuperare il ramo del collega con `git fetch origin hackab-vpp` e confrontare il modello precedente con i nuovi diagrammi.
2. Identificare casi d'uso, classi e sequenze effettivamente elaborati. Risolvere le incongruenze rilevanti e integrare la revisione del VPP prima di implementarne le novità.
3. Sviluppare solo i flussi progettati. Aggiornare i test di dominio, le API e la collection interessati. Conservare nei commit il numero dell'iterazione VPP e il riferimento alla revisione del modello.

Alla revisione `def4c59` IT3 contiene i casi d'uso. Le relative sequenze e classi di progetto sono ancora da definire.
