# Stato della progettazione

Il [modello di HackHub](../VisualParadigm/HackAB.vpp) della release `v0.1` coincide con `3ed0f6e` del ramo di progettazione `hackab-vpp`. Il confronto fra `5524424` (IT3), `1dca067` (prima versione IT4) e `3ed0f6e` (correzioni IT3 e IT4) comprende i casi d'uso, *Analysis Diagram 4*, *Project Diagram 4* e i diagrammi di sequenza. Le cinque sequenze IT4 coprono UC435, UC422, UC421, UC437 e UC414. UC420 aggiorna la consultazione delle consegne da cui il giudice avvia la revisione.

La tabella conserva gli identificativi delle iterazioni originali. Nel catalogo IT4 i numeri sono cambiati, ad esempio UC386 è diventato UC420 e UC400 è diventato UC434.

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
| IT4 · UC435 Richiesta di supporto | `MessaggioService`, `MessaggioFactory`, `MessaggioDispatcher` | `MessaggiTest`, 07 |
| IT4 · UC422 Casella del mentore | `MessaggioRepository`, `MessaggioMapper` | `MessaggiTest`, 07 |
| IT4 · UC420 e UC421 Revisione | `SottomissioniService`, `Valutazione`, `RepositoryValutazione` | `ValutazioneTest`, 08 |
| IT4 · UC437 Giudizio del proprio team | `SottomissioniService`, `ValutazioneMapper` | `ValutazioneTest`, 08 |
| IT4 · UC414 Designazione del vincitore | `HackathonService`, `ProclamazioneService`, `Hackathon` | `ProclamazioneTest`, 09 |

**Builder**. `HackathonBuilder` raccoglie dati dell'evento, organizzatore, giudice e mentori prima di costruire un evento valido.

**Strategy**. `SottomissioniService` seleziona un `SottomissioneValidator` tramite `supports`. `LinkValidator` controlla l'URI, `FileValidator` verifica la dimensione e la firma iniziale dei file.

**Factory e Observer**. `MessaggioFactory` costruisce una sola comunicazione per i destinatari distinti. Dopo il commit, `MessaggioDispatcher` invoca gli osservatori per ciascun destinatario. `SMTPNotifier` è configurabile. Una notifica fallita non modifica la casella e non genera un secondo invio.

## Regole consolidate

- **Leader**. La prima versione consentiva gli inviti ai membri del team. IT2 introduce `RuoloTeam` e riserva al leader inviti, iscrizione e ritiro. Ogni membro può inviare la consegna. L'accettazione di un invito ricontrolla capienza, scadenze e incompatibilità con lo staff per gli eventi attivi. La rosa resta bloccata fino alla conclusione.
- **Accesso**. IT3 espone il catalogo ai visitatori e completa il login con gli incarichi per evento e il ruolo nel team. L'identità proviene dalla sessione e le autorizzazioni vengono rilette dai dati correnti.
- **Ritiro**. La sequenza aggiornata conserva il team e modifica l'iscrizione. Gli elenchi dello staff escludono team ritirati e squalificati.
- **Scadenze**. La consegna è possibile da `dataInizio` inclusa a `dataFine` esclusa. Se omessa, `dataInizioValutazione` coincide con `dataFine`. La scelta di posticiparla non proroga la consegna.
- **Sottomissioni**. UC400 conferma la sostituzione. La PUT conferma l'invio della versione corrente, perciò l'elenco UC386 contiene zero o una consegna per team. L'accesso al dettaglio ricontrolla incarico, evento, team e ID.
- **Confini IT3**. UC385 legge gli annunci pubblici. Il relativo elenco rimane vuoto per gli eventi appena creati. I messaggi privati non vi compaiono. UC386 segnala il punto di estensione per UC387 senza assegnare voti. UC409 supporta l'invio ordinario ai team attivi. Il percorso speciale riservato a un team appena squalificato richiede il flusso UC383 e non è attivabile dal client in questa iterazione.

## IT4 · Regole della versione 0.1

- **Supporto**. Il mittente è l'utente autenticato. Il servizio verifica l'appartenenza al team e l'iscrizione attiva. Salva i destinatari insieme al messaggio e verifica di nuovo l'incarico del mentore alla lettura. La categoria distingue le richieste dalle comunicazioni ordinarie, incluse quelle già salvate in IT3.
- **Giudizio**. La relazione univoca tra consegna e valutazione determina `valutata`. Voto, testo e data sono salvati insieme. Una seconda conferma restituisce il giudizio iniziale. UC437 consente al team di leggerlo soltanto in `IN_VALUTAZIONE`. Con la proclamazione il team perde accesso al giudizio.
- **Versioni**. Il server salva ogni versione accettata come nuova riga. L'ID progressivo assegnato da H2 (`IDENTITY`) identifica la versione e fornisce `ordineAcquisizione`. L'eliminazione della versione precedente e il nuovo inserimento sono nella stessa transazione. Una scrittura fallita ripristina contenuto, data e progressivo. Il giudice che riapre un ID superato riceve `404`.
- **Classifica**. UC434 mantiene una sola versione per iscrizione. Il voto di quella versione coincide con la media del team. A parità prevale l'invio più antico. A parità anche di istante, UC414 assegna la precedenza al progressivo minore. Un progressivo mancante o duplicato impedisce la conferma.
- **Conferma**. L'organizzatore restituisce l'anteprima completa. Il server blocca l'evento, ricalcola l'ordine e confronta le posizioni, inclusi voto, istante e progressivo di acquisizione. Lo stesso blocco serializza consegne e valutazioni. L'associazione al vincitore determina `CONCLUSO`, così il rollback lascia l'evento in valutazione.
- **Confini del rilascio**. UC441 (presa in carico), UC423 (incontro) e UC415 (premio) compaiono nel catalogo senza una sequenza IT4 dedicata. Le richieste restano `APERTA` e la proclamazione conclude la gara senza erogare il premio. Restano fuori anche segnalazioni e squalifiche.

## Verifica e tracciabilità

`TransazioniTest` simula un errore del database durante la sostituzione e due conferme simultanee del giudice. `ProclamazioneTest` copre la priorità del voto, dell'istante e del progressivo, la conferma alterata e il blocco se mancano giudizi. Le cartelle 04, 08 e 09 della collection riproducono lo spareggio usando l'orologio demo.

Il tag `v0.1` identifica il rilascio su `main`. La storia di `develop` include il merge del VPP definitivo (`4cbe965`). Il modello rimane consultabile in Git anche dopo la chiusura del ramo `hackab-vpp`.
