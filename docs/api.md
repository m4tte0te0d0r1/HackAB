# API disponibili fino a IT4

Base locale `http://127.0.0.1:8080/api`. I percorsi nella tabella sono relativi alla base. La [collection Postman](../postman/HackHub.postman_collection.json) contiene esempi eseguibili.

Usa JSON e date ISO 8601 con offset, ad esempio `2030-05-10T09:00:00Z`. Il catalogo e la scheda evento sono pubblici. Per le funzioni riservate, dopo la registrazione e il login invia `Authorization: Bearer <token>`. Il token identifica l'utente e dura otto ore reali, salvo logout o riavvio del server. I ruoli dipendono dal team e dallo specifico hackathon.

| Metodo e percorso | Operazione |
| --- | --- |
| `POST /auth/registrazione` | Registra nome, cognome, nickname, email e password. |
| `POST /auth/login` | Restituisce token, profilo, ruolo nel team e incarichi per evento. I ruoli della risposta sono quelli al momento del login. Ogni richiesta verifica i permessi correnti. |
| `POST /auth/logout` | Revoca il token corrente. |
| `GET /utenti` | Elenca gli utenti per formare lo staff. Aggiungi `?liberi=true` per gli inviti a utenti senza team. |
| `POST /team` | Crea un team con il nome indicato. Il fondatore è il leader. |
| `GET /team` | Restituisce il team del chiamante con membri e ruoli. |
| `POST /inviti` | Il leader invia un invito indicando `destinatarioId`. |
| `GET /inviti` | Restituisce gli inviti ricevuti in attesa. |
| `PUT /inviti/{id}?accetta=true` | Il destinatario accetta. Con `false` rifiuta. |
| `POST /hackathon` | Crea l'evento con un giudice e almeno un mentore. L'autore diventa organizzatore. |
| `GET /hackathon` | Catalogo pubblico. Di default restituisce gli eventi con iscrizioni aperte. Con `?stato=IN_CORSO` filtra sullo stato richiesto. |
| `GET /hackathon/{id}` | Dettaglio pubblico con regolamento, premio, limite membri e annunci pubblici. |
| `GET /hackathon/{id}/candidati-mentori` | L'organizzatore consulta i candidati disponibili. |
| `POST /hackathon/{id}/mentori` | L'organizzatore aggiunge mentori con un array di ID. |
| `PUT /hackathon/{id}/iscrizione` | Il leader iscrive la squadra entro la scadenza, rispettando capienza e incompatibilità tra date. |
| `DELETE /hackathon/{id}/iscrizione` | Il leader ritira l'iscrizione entro la scadenza. |
| `GET /sottomissioni/formati` | Elenca i formati gestiti dai validatori. |
| `PUT /hackathon/{id}/sottomissione` | Un membro del team iscritto invia o sostituisce la consegna durante la gara. Ogni versione ha un nuovo `id` e un nuovo `ordineAcquisizione` assegnati dal server. Conserva l'ultimo ID per le letture successive. |
| `GET /hackathon/{id}/sottomissione` | Restituisce la consegna corrente del proprio team. |

### Consultazione dello staff e messaggi

Il catalogo accetta `IN_ISCRIZIONE`, `IN_CORSO`, `IN_VALUTAZIONE` e `CONCLUSO`. Il filtro esplicito considera lo stato. L'elenco iniziale considera anche la scadenza, quindi un evento in attesa di inizio può essere in `IN_ISCRIZIONE` con `iscrizioniAperte=false`.

| Metodo e percorso | Operazione |
| --- | --- |
| `GET /hackathon/{id}/partecipanti` | Lo staff dell'evento vede i team con iscrizione attiva. |
| `GET /hackathon/{id}/partecipanti/{team}` | Mostra membri e ruoli, incluso il leader. |
| `GET /hackathon/{id}/partecipanti/{team}/sottomissioni` | Riepiloghi con nome, formato e data. In assenza di consegne restituisce una lista vuota. |
| `GET /hackathon/{id}/partecipanti/{team}/sottomissioni/{consegna}` | Contenuto della consegna. Il flag `revisioneDisponibile` è attivo per il giudice assegnato durante la valutazione finché manca il giudizio. Durante la valutazione il dettaglio mostra al giudice l'eventuale voto già registrato. Un ID sostituito restituisce `404`. |
| `GET /hackathon/{id}/colleghi` | Membri dello staff dell'evento eccetto il chiamante. |
| `POST /hackathon/{id}/messaggi/team` | L'organizzatore seleziona ID di team iscritti. I destinatari sono i membri di quei team al momento dell'invio. |
| `POST /hackathon/{id}/messaggi/staff` | Un membro dello staff seleziona ID utente di colleghi dello stesso evento. Il mittente è escluso. |
| `GET /messaggi` | Casella del chiamante ordinata per data e ID decrescenti. Restituisce solo i riepiloghi. |
| `GET /messaggi/{id}` | Testo e riepilogo. Un ID assente o destinato ad altri restituisce `404`. |

Entrambi gli invii utilizzano lo stesso formato. Gli ID in questo esempio sono indicativi.

```json
{
  "destinatari": [2, 5],
  "contenuto": "Il punto di ritrovo è l'aula 3."
}
```

La selezione deve essere valida per intero. Duplicati e mittente nello staff vengono rimossi. È necessario almeno un destinatario e un testo da 1 a 2000 caratteri dopo la rimozione degli spazi esterni. La risposta `201` contiene l'ID del messaggio, gli ID utente raggiunti in casella e l'esito delle notifiche. Non ripetere il POST per un avviso fallito, perché il messaggio è già salvato.

### IT4 · Supporto durante la gara

Tutti i percorsi di questa sezione e delle due successive sono relativi a `/api/hackathon/{id}`. Il profilo demo percorre queste operazioni nelle cartelle Postman 07, 08 e 09.

| Metodo e percorso | Operazione |
| --- | --- |
| `GET /supporto/modulo` | Verifica che il membro appartenga a un team iscritto e restituisce team ed evento. |
| `POST /supporto` | Invia `{"oggetto":"Ambiente","contenuto":"Come avviamo la demo?"}` a tutti i mentori assegnati. Restituisce `201` con ID, destinatari ed esito delle notifiche. |
| `GET /supporto` | Il mentore riceve solo le proprie richieste per l'evento, dalla più recente. Una casella vuota restituisce `[]`. |
| `GET /supporto/{richiesta}` | Il mentore destinatario legge anche mittente e contenuto. Lo stato rimane `APERTA`. |

Il supporto richiede `IN_CORSO`. Oggetto e contenuto sono obbligatori, fino a 150 e 2000 caratteri. Le richieste sono escluse da `/api/messaggi`. Se il salvataggio fallisce, `503` restituisce la `bozza` al mittente. Il rollback della scrittura attiva un avviso tecnico all'organizzatore tramite SMTP, se configurato, senza testo della richiesta. Un guasto SMTP dopo la registrazione lascia la richiesta disponibile.

### IT4 · Revisione e accesso al giudizio

| Metodo e percorso | Operazione |
| --- | --- |
| `GET /sottomissioni` | Lo staff legge i riepiloghi di tutti i team. Solo il giudice riceve il valore di `valutata`. |
| `POST /partecipanti/{team}/sottomissioni/{consegna}/valutazione/anteprima` | Il giudice verifica `{"voto":9,"commento":"Soluzione completa e testata"}` senza scrivere. |
| `POST /partecipanti/{team}/sottomissioni/{consegna}/valutazione` | Conferma gli stessi dati. Restituisce `registrata`, il giudizio e il numero `daValutare`. Una ripetizione restituisce `registrata=false` e il giudizio già salvato. |
| `GET /sottomissioni/{consegna}/valutazione` | Il membro legge voto, commento e data del proprio team. `404` se la consegna non è ancora valutata. |

La revisione e l'accesso del team al voto richiedono `IN_VALUTAZIONE`. Il voto è un intero da 0 a 10 inclusi. Il commento è obbligatorio e ammette fino a 2000 caratteri. Per annullare basta fermarsi all'anteprima.

### IT4 · Proclamazione

| Metodo e percorso | Operazione |
| --- | --- |
| `GET /classifica` | L'organizzatore riceve le `posizioni` ordinate per `punteggio` decrescente, `dataInvio` crescente e `ordineAcquisizione` crescente. `teamVincitoreId` resta nullo fino alla conferma. |
| `POST /proclamazione` | Invia come corpo l'intera risposta della GET. Il server ricalcola la classifica, verifica la corrispondenza e registra il vincitore. |

Nessuna consegna ammessa, giudizi mancanti o progressivi incoerenti producono `409`. A parità di voto e istante vince il team con il progressivo minore. Il server scarta le versioni sostituite. Se l'anteprima è cambiata, richiedila di nuovo. La conferma conclude l'evento. La scheda pubblica riporta `teamVincitoreId`, la classifica resta consultabile dall'organizzatore e una nuova proclamazione viene respinta.

### Notifiche SMTP facoltative

In assenza di configurazione o in demo l'esito è `DISATTIVATE`. Per un server SMTP compatibile, fuori dalla demo, configura `HACKHUB_SMTP_ATTIVO=true`, `HACKHUB_SMTP_MITTENTE`, `SPRING_MAIL_HOST` e `SPRING_MAIL_PORT`. Usa le proprietà Spring Mail di autenticazione e TLS richieste dal server, con credenziali esterne al repository.

Ogni email è indirizzata a una sola persona e segnala l'evento senza riportare il testo privato. Gli esiti `INVIATE`, `PARZIALI` e `FALLITE` descrivono le chiamate al servizio SMTP. Non garantiscono la lettura delle email. In caso di errore il sistema registra il problema e continua con i destinatari successivi senza reinvii automatici.

### Esempio di consegna tramite link

```json
{
  "nome": "Prototipo",
  "formato": "LINK",
  "link": "https://example.org/prototipo"
}
```

Per `PDF` e `ZIP` usa il campo `file` con il contenuto Base64, omettendo `link`. Il limite è 5 MiB decodificati. Il server controlla l'intestazione binaria senza estrarre archivi o scaricare URL.

Gli errori di dominio riportano il campo `errore`. I codici principali sono `400` per dati invalidi, `401` per autenticazione assente o errata, `403` per autorizzazione mancante, `404` per risorsa assente e `409` per conflitti di stato.

## Strumenti riservati al profilo demo

`GET /demo/orologio` legge il tempo della simulazione. `POST /demo/orologio?secondi=1200` lo avanza per tutti gli utenti. Entrambe le operazioni richiedono un token. La collection calcola le scadenze a partire dall'orologio demo e lo avanza per provare le consegne entro e oltre la scadenza.
