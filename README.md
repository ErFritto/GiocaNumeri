# GiocaNumeri

Due giocatori, gigi e guizo, inseriscono ciascuno un numero intero positivo e
una parola. Il programma ripete la richiesta se il valore è fuori intervallo
o se la parola è vuota o contiene caratteri diversi dalle lettere.
La fine dell'input prima di completare le scelte annulla la partita.

Ogni giocatore conta da 1 fino al numero scelto, guadagna un punto per ogni
numero stampato e alla fine mostra il numero, il punteggio e la parola in
maiuscolo. Il secondo giocatore parte dopo 5 secondi. Con numeri piccoli il
primo può finire prima che parta il secondo. Con numeri più grandi le stampe
possono intercalarsi.

## Versioni Java

| Package | Come viene eseguito il giocatore |
| --- | --- |
| `giocanumeri` | `Giocatore` estende `Thread`. Il main chiama `start()` direttamente sull'oggetto. |
| `giocanumeri2` | `Giocatore` implementa `Runnable`. Il main crea un `Thread` e gli passa il giocatore. |

In entrambi i package, `GiocaNumeri` legge le scelte con un solo scanner e
crea due `Giocatore`. Ogni giocatore mantiene il proprio punteggio in un campo
di istanza, aggiornato esclusivamente dal suo thread.

## Thread ed eccezioni

| Metodo | Comportamento |
| --- | --- |
| `start()` | Avvia il thread, che passa da `NEW` a `RUNNABLE` ed esegue `run()`. |
| `sleep()` | Mette il thread corrente in `TIMED_WAITING`: 2 secondi dopo ogni stampa del conteggio e 5 secondi tra i due avvii. |
| `yield()` | Suggerisce allo scheduler di far proseguire un altro thread. L'ordine delle stampe dipende dallo scheduler. |
| `join()` | Il main attende ogni giocatore ancora attivo e riprende quando entrambi sono terminati. |
| `currentThread()`, `getId()`, `getName()`, `getPriority()`, `getState()` | Leggono le caratteristiche del thread all'avvio. |

`System.nanoTime()` misura la durata del gioco e di ciascun giocatore. Le
durate sono mostrate in millisecondi. `NumberFormatException` viene gestita
durante la lettura del numero. Se `sleep()` o `join()` generano
`InterruptedException`, il thread ripristina il proprio stato di interruzione
e il programma segnala l'evento su `System.err`.

## Avvio

Da IntelliJ IDEA si può eseguire il main di uno dei due package. Dal terminale,
nella cartella principale del progetto:

```bash
javac -encoding UTF-8 -d out src/giocanumeri/*.java src/giocanumeri2/*.java
java -cp out giocanumeri.GiocaNumeri
java -cp out giocanumeri2.GiocaNumeri
```

Il repository del progetto è su [GitHub](https://github.com/ErFritto/GiocaNumeri).

## Diagrammi

```mermaid
classDiagram
    class AvvioThread["giocanumeri.GiocaNumeri"]
    class GiocatoreThread["giocanumeri.Giocatore"]
    class AvvioRunnable["giocanumeri2.GiocaNumeri"]
    class GiocatoreRunnable["giocanumeri2.Giocatore"]
    AvvioThread ..> GiocatoreThread : crea
    GiocatoreThread --|> Thread
    AvvioRunnable ..> GiocatoreRunnable : crea
    AvvioRunnable ..> Thread : avvia
    GiocatoreRunnable ..|> Runnable
```

```mermaid
stateDiagram-v2
    [*] --> NEW
    NEW --> RUNNABLE : start()
    RUNNABLE --> RUNNABLE : yield()
    RUNNABLE --> TIMED_WAITING : sleep()
    TIMED_WAITING --> RUNNABLE : fine pausa o interruzione
    RUNNABLE --> WAITING : join() su thread attivo
    WAITING --> RUNNABLE : fine del thread atteso o interruzione
    RUNNABLE --> TERMINATED : fine di run()
    TERMINATED --> [*]
```

## GiocaNumeri sicuro

Il branch `sicuro` estende la versione `giocanumeri2`. Al termine del
conteggio, `Cifratura` genera una chiave AES da 128 bit per la giocata e cifra
la parola in maiuscolo usando AES-GCM. Il risultato contiene il vettore di
inizializzazione e il testo cifrato con il tag, entrambi in Base64 e separati
da `:`. La chiave vive solo in memoria. I dati salvati servono all'esercizio
di cifratura e la partita termina senza conservare una chiave di recupero.

`GestoreFile` aggiunge numero, punteggio e parola cifrata a
`<id giocatore> - gioco del <ggmmyyyy>.txt` nella directory di avvio. L'id
è quello del thread. Durante il conteggio si vedono i passi intermedi. Il
numero scelto compare nel riepilogo dopo il salvataggio. Se la cifratura o il salvataggio fallisce, il giocatore segnala
`GeneralSecurityException` o `IOException` su `System.err` e il riepilogo
della sua giocata viene omesso.

```mermaid
classDiagram
    GiocaNumeri ..> Giocatore : crea
    Giocatore ..|> Runnable
    Giocatore ..> Cifratura : cifra
    Giocatore ..> GestoreFile : salva
```

```mermaid
flowchart LR
    G[Giocatore] --> A([Inserisce numero e parola])
    G --> B([Legge il riepilogo])
    subgraph Applicazione
        A --> C([Esegue il conteggio])
        C --> D([Cifra la parola])
        D --> E([Salva la giocata])
        E --> B
    end
```
