# HackHub · Backend Java 0.1

HackHub gestisce una gara tra team, dalla registrazione alla proclamazione del vincitore. La versione `0.1` espone API REST con Java 21, Spring Boot e H2. Segue le quattro iterazioni del [modello Visual Paradigm](VisualParadigm/HackAB.vpp) fino alla revisione `3ed0f6e`. La [traccia](Progetto%20IDS%2025_26.pdf) descrive il sistema complessivo.

**Per la presentazione** scarica il JAR e la collection dalla [release v0.1](https://github.com/m4tte0te0d0r1/HackAB/releases/tag/v0.1). Con Java 21, dalla cartella dei download esegui

```shell
java -jar hackhub-0.1.jar --spring.profiles.active=demo
```

Attendi `Started HackHubApplication` e importa `HackHub.postman_collection.json` in Postman. Avvia **Run collection** su tutte le cartelle in ordine. La base preimpostata è `http://127.0.0.1:8080/api`. Non servono account preesistenti, un database esterno o un server di posta.

## Percorso della demo

| Cartelle | Cosa osservare |
| --- | --- |
| 01–03 | Sette utenti si registrano. I team Ada e Grace si iscrivono alla stessa gara. Si verificano ruoli, inviti, ritiro e nuova iscrizione. |
| 04–06 | Ada invia e sostituisce la consegna. Lo staff può aprire solo la versione corrente. La casella privata rimane separata dal catalogo pubblico. |
| 07 | Un membro di Ada chiede supporto. Entrambi i mentori ricevono la richiesta. Il giudice non ha accesso al testo. |
| 08 | Il giudice assegna 9 a entrambi i lavori. Il giudizio è leggibile dal rispettivo team durante la valutazione. Una seconda conferma lascia invariato il primo voto. |
| 09 | L'organizzatore verifica e conferma la classifica. Vince Grace perché, a parità di voto e istante, la sua versione valida è stata acquisita prima dell'ultima versione di Ada. Lo stato passa a `CONCLUSO`. |

Le 112 richieste includono rifiuti previsti per verificare i permessi. Un'esecuzione completa conta 176 asserzioni e zero errori di test. La demo usa H2 in memoria e un orologio condiviso che avanza a comando. Ogni esecuzione crea nuovi utenti. Il riavvio azzera i dati. Il profilo `demo` disattiva SMTP.

## Dalla progettazione al codice

| Iterazione | Modello | Codice | Flussi realizzati |
| --- | --- | --- | --- |
| IT1 | `e54c368` | `394055b` | Creazione team, invio e gestione degli inviti, creazione hackathon con staff |
| IT2 | `783c8e2` | `0117836` | Leader, autenticazione, aggiunta mentori, iscrizione e ritiro, consegna e lettura dell'elaborato del proprio team |
| IT3 | `5524424` | `af41dc4` e `bf1fecc` | Catalogo pubblico, login con ruoli, consultazione di team e consegne da parte dello staff, messaggi e notifiche SMTP |
| IT4 | `1dca067` e `3ed0f6e` | `26c72b3`, `52b2f38`, `abd459b`, `1b7f503` e `145fb25` | Richiesta e lettura del supporto, revisione, accesso al giudizio e proclamazione |

Le prime due iterazioni sono verificabili in Java SE. Dopo il porting, il backend espone i flussi tramite Spring Boot e REST. La [nota di progettazione](docs/progettazione.md) collega le sequenze alle classi, spiega i pattern e delimita i flussi progettati. Presa in carico, Calendar, segnalazioni, squalifiche ed erogazione del premio restano fuori dalle sequenze implementate.

## Compilazione e verifiche

Dalla radice del repository con JDK 21, su Windows PowerShell esegui

```powershell
.\mvnw.cmd clean verify
java -jar target/hackhub-0.1.jar --spring.profiles.active=demo
```

Su Linux e macOS usa `./mvnw clean verify`. Al primo avvio il wrapper scarica Maven e le dipendenze. Con il server demo avviato importa [la collection Postman](postman/HackHub.postman_collection.json) oppure, se disponi di Node.js, usa Newman.

```shell
npx --yes newman@6 run postman/HackHub.postman_collection.json --bail
```

Per utilizzare H2 su disco in `./data` e l'ora reale avvia `java -jar target/hackhub-0.1.jar` senza profilo. La collection completa richiede invece l'orologio demo.

[Vedi gli endpoint e la configurazione delle notifiche](docs/api.md).
