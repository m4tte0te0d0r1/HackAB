# HackHub · Backend in sviluppo

**Stato attuale · IT2**. Il codice segue il [modello Visual Paradigm](VisualParadigm/HackAB.vpp) alla revisione `783c8e2`. La [traccia](Progetto%20IDS%2025_26.pdf) descrive il sistema finale. Il ramo del collega `hackab-vpp` contiene anche una prima bozza di IT3 con i casi d'uso, ancora in progettazione.

## Dalla progettazione al codice

| Iterazione | Modello | Java SE | Flussi realizzati |
| --- | --- | --- | --- |
| IT1 | `e54c368` | `394055b` | Creazione team, invio e gestione degli inviti, creazione hackathon con staff |
| IT2 | `783c8e2` | `0117836` | Leader, autenticazione, aggiunta mentori, iscrizione e ritiro, consegna e lettura dell'elaborato del proprio team |

Il porting su Spring Boot rende disponibili via REST i servizi delle due iterazioni. La [nota di progettazione](docs/progettazione.md) collega le sequenze alle classi, indica le scelte da verificare con il collega e descrive come proseguire al prossimo aggiornamento del VPP.

## Prova in locale

Serve un JDK 21. Dalla radice del progetto in PowerShell esegui

```powershell
.\mvnw.cmd clean verify
java -jar target/hackhub-1.0.0-SNAPSHOT.jar --spring.profiles.active=demo
```

Per Linux e macOS usa `./mvnw clean verify`. Al primo avvio Maven Wrapper scarica Maven e le dipendenze.

1. Attendi `Started HackHubApplication`. Importa [la collection Postman](postman/HackHub.postman_collection.json).
2. Esegui **Run collection** dall'inizio con tutte le cartelle in ordine. La variabile `baseUrl` è già impostata su `http://127.0.0.1:8080/api`.
3. Il runner registra sei account, crea il team e l'evento, verifica inviti e iscrizioni e aggiorna la consegna da due membri dello stesso team. Controlla anche il rifiuto di una consegna oltre il termine.

La collection usa quattro cartelle per ordinare le richieste della demo. La numerazione delle cartelle indica l'ordine di esecuzione. Per una prova da riga di comando, con Node.js disponibile, usa `npx.cmd --yes newman@6 run postman/HackHub.postman_collection.json --bail`.

Il profilo `demo` usa H2 in memoria e un orologio condiviso che avanza a comando. Il riavvio azzera i dati. Per utilizzare H2 su disco in `./data` e l'ora reale avvia `java -jar target/hackhub-1.0.0-SNAPSHOT.jar` senza profilo.

[Vedi gli endpoint e il formato delle richieste](docs/api.md).
