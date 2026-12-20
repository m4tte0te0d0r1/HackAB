# HackHub · Backend in sviluppo

**Stato attuale · IT4 in revisione**. Il codice segue il [modello Visual Paradigm](VisualParadigm/HackAB.vpp) alla revisione `1dca067` del ramo `hackab-vpp`. La [traccia](Progetto%20IDS%2025_26.pdf) descrive il sistema finale.

## Dalla progettazione al codice

| Iterazione | Modello | Codice | Flussi realizzati |
| --- | --- | --- | --- |
| IT1 | `e54c368` | `394055b` | Creazione team, invio e gestione degli inviti, creazione hackathon con staff |
| IT2 | `783c8e2` | `0117836` | Leader, autenticazione, aggiunta mentori, iscrizione e ritiro, consegna e lettura dell'elaborato del proprio team |
| IT3 | `5524424` | `af41dc4` e `bf1fecc` | Catalogo pubblico, login con ruoli, consultazione di team e consegne da parte dello staff, messaggi e notifiche SMTP |
| IT4 | `1dca067` | `26c72b3`, `52b2f38` e `abd459b` | Richiesta e lettura del supporto, revisione, accesso al giudizio e proclamazione |

Le prime due iterazioni sono verificabili in Java SE. Dopo il porting, il backend espone i flussi tramite Spring Boot e REST. La [nota di progettazione](docs/progettazione.md) collega le sequenze alle classi, indica le scelte da verificare con il collega e descrive come proseguire al prossimo aggiornamento del VPP.

## Prova in locale

Serve un JDK 21. Dalla radice del progetto in PowerShell esegui

```powershell
.\mvnw.cmd clean verify
java -jar target/hackhub-1.0.0-SNAPSHOT.jar --spring.profiles.active=demo
```

Per Linux e macOS usa `./mvnw clean verify`. Al primo avvio Maven Wrapper scarica Maven e le dipendenze.

1. Attendi `Started HackHubApplication`. Importa [la collection Postman](postman/HackHub.postman_collection.json).
2. Esegui **Run collection** dall'inizio con tutte le cartelle in ordine. La variabile `baseUrl` è già impostata su `http://127.0.0.1:8080/api`.
3. Il runner registra sei account, crea il team e l'evento, verifica inviti e iscrizioni e aggiorna la consegna da due membri dello stesso team. Verifica anche la visibilità del catalogo, i permessi dello staff, le caselle dei destinatari e il rifiuto di una consegna oltre il termine. Durante la gara il team contatta i mentori. Poi il giudice valuta, il team legge il giudizio e l'organizzatore conferma la classifica.

La collection usa nove cartelle con 102 richieste per ordinare le richieste della demo. La numerazione delle cartelle indica l'ordine di esecuzione. Per una prova da riga di comando, con Node.js disponibile, usa `npx.cmd --yes newman@6 run postman/HackHub.postman_collection.json --bail`.

Il profilo `demo` usa H2 in memoria e un orologio condiviso che avanza a comando. Il riavvio azzera i dati. Per utilizzare H2 su disco in `./data` e l'ora reale avvia `java -jar target/hackhub-1.0.0-SNAPSHOT.jar` senza profilo.

Le comunicazioni rimangono in casella anche quando le notifiche esterne sono disattivate. Il profilo demo esclude sempre SMTP.

[Vedi gli endpoint e la configurazione delle notifiche](docs/api.md).
