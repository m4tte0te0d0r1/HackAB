# Stato della progettazione

La copia di [HackAB.vpp](../VisualParadigm/HackAB.vpp) nel ramo di sviluppo coincide con la revisione `5524424` del collega. IT3 si basa su *Analysis Diagram 3*, *Project Diagram 3* e sulle sette sequenze marcate IT3. I diagrammi precedenti sono stati confrontati con la revisione `783c8e2`.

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
| UC393 · Effettuare l'accesso | `GestoreAutenticazione`, `AuthService`, `UtenteService` | `ApiTest`, 01 e 05 |
| UC385 · Visualizzare eventi | `GestoreHackathon`, `HackathonService` | `ConsultazioneTest`, 01 e 05 |
| UC398 · Team partecipanti | `GestoreIscrizioni`, `IscrizioneService` | `ConsultazioneTest`, 03 e 05 |
| UC386 · Consegne dei team | `GestoreSottomissioni`, `SottomissioniService` | `ConsultazioneTest`, 05 |
| UC409 · Comunicazioni ai team | `GestoreMessaggi`, `MessaggioService`, `MessaggioFactory` | `MessaggiTest`, 06 |
| UC410 · Comunicazioni allo staff | `StaffService`, `MessaggioService`, `MessaggioDispatcher` | `MessaggiTest`, 06 |
| UC404 · Casella ricevuti | `MessaggioRepository`, `MessaggioMapper` | `MessaggiTest`, 06 |

**Builder**. `HackathonBuilder` raccoglie dati dell'evento, organizzatore, giudice e mentori prima di costruire un evento valido.

**Strategy**. `SottomissioniService` seleziona un `SottomissioneValidator` tramite `supports`. `LinkValidator` controlla l'URI, `FileValidator` verifica la dimensione e la firma iniziale dei file.

**Factory e Observer**. `MessaggioFactory` costruisce una sola comunicazione per i destinatari distinti. Dopo il commit, `MessaggioDispatcher` invoca gli osservatori per ciascun destinatario. `SMTPNotifier` è configurabile. Una notifica fallita non modifica la casella e non genera un secondo invio.

## Decisioni e punti da allineare

- **Leader**. La prima versione consentiva gli inviti ai membri del team. IT2 introduce `RuoloTeam` e riserva al leader inviti, iscrizione e ritiro. Ogni membro può inviare la consegna.
- **Accesso**. IT3 espone il catalogo ai visitatori e completa il login con gli incarichi per evento e il ruolo nel team. L'identità proviene dalla sessione e le autorizzazioni vengono rilette dai dati correnti.
- **Ritiro**. La sequenza aggiornata conserva il team e modifica l'iscrizione. Gli elenchi dello staff escludono team ritirati e squalificati.
- **Scadenze**. La consegna è possibile da `dataInizio` inclusa a `dataFine` esclusa. Se omessa, `dataInizioValutazione` coincide con `dataFine`. La scelta di posticiparla non proroga la consegna.
- **Sottomissioni**. UC400 conferma la sostituzione. La PUT conferma l'invio della versione corrente, perciò l'elenco UC386 contiene zero o una consegna per team. L'accesso al dettaglio ricontrolla incarico, evento, team e ID.
- **Confini IT3**. UC385 legge gli annunci pubblici. Il relativo elenco rimane vuoto per gli eventi appena creati. I messaggi privati non vi compaiono. UC386 segnala il punto di estensione per UC387 senza assegnare voti. UC409 supporta l'invio ordinario ai team attivi. Il percorso speciale riservato a un team appena squalificato richiede il flusso UC383 e non è attivabile dal client in questa iterazione.

## Prossimo avanzamento

1. Recuperare il ramo del collega con `git fetch origin hackab-vpp` e confrontare il modello precedente con i nuovi diagrammi.
2. Identificare casi d'uso, classi e sequenze effettivamente elaborati. Risolvere le incongruenze rilevanti e integrare la revisione del VPP prima di implementarne le novità.
3. Sviluppare solo i flussi progettati. Aggiornare i test di dominio, le API e la collection interessati. Conservare nei commit il numero dell'iterazione VPP e il riferimento alla revisione del modello.
