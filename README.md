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

| Package              | Come viene eseguito il giocatore |
|----------------------| --- |
| `giocanumeri`        | `Giocatore` estende `Thread`. Il main chiama `start()` direttamente sull'oggetto. |
| `giocanumeri_sicuro` | `Giocatore` implementa `Runnable`. Il main crea un `Thread` e gli passa il giocatore. |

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


## GiocaNumeri sicuro

Il branch `sicuro` estende la versione `giocanumeri_sicuro`. Al termine del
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


