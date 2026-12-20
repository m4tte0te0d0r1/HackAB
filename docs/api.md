# API disponibili fino a IT2

Base locale `http://127.0.0.1:8080/api`. I percorsi nella tabella sono relativi alla base. La [collection Postman](../postman/HackHub.postman_collection.json) contiene esempi eseguibili.

Usa JSON e date ISO 8601 con offset, ad esempio `2030-05-10T09:00:00Z`. Dopo la registrazione e il login invia `Authorization: Bearer <token>`. Il token identifica l'utente e dura otto ore reali, salvo logout o riavvio del server. I ruoli dipendono dal team e dallo specifico hackathon.

| Metodo e percorso | Operazione |
| --- | --- |
| `POST /auth/registrazione` | Registra nome, cognome, nickname, email e password. |
| `POST /auth/login` | Restituisce token e profilo a partire da email e password. |
| `POST /auth/logout` | Revoca il token corrente. |
| `GET /utenti` | Elenca gli utenti per formare lo staff. Aggiungi `?liberi=true` per gli inviti a utenti senza team. |
| `POST /team` | Crea un team con il nome indicato. Il fondatore è il leader. |
| `GET /team` | Restituisce il team del chiamante con membri e ruoli. |
| `POST /inviti` | Il leader invia un invito indicando `destinatarioId`. |
| `GET /inviti` | Restituisce gli inviti ricevuti in attesa. |
| `PUT /inviti/{id}?accetta=true` | Il destinatario accetta. Con `false` rifiuta. |
| `POST /hackathon` | Crea l'evento con un giudice e almeno un mentore. L'autore diventa organizzatore. |
| `GET /hackathon` | Restituisce gli eventi aperti per la sequenza di iscrizione. |
| `GET /hackathon/{id}/candidati-mentori` | L'organizzatore consulta i candidati disponibili. |
| `POST /hackathon/{id}/mentori` | L'organizzatore aggiunge mentori con un array di ID. |
| `PUT /hackathon/{id}/iscrizione` | Il leader iscrive la squadra entro la scadenza, rispettando capienza e incompatibilità tra date. |
| `DELETE /hackathon/{id}/iscrizione` | Il leader ritira l'iscrizione entro la scadenza. |
| `GET /sottomissioni/formati` | Elenca i formati gestiti dai validatori. |
| `PUT /hackathon/{id}/sottomissione` | Un membro del team iscritto invia o sostituisce la consegna durante la gara. |
| `GET /hackathon/{id}/sottomissione` | Restituisce la consegna corrente del proprio team. |

Esempio di consegna tramite link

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
