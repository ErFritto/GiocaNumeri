package giocanumeri_sicuro;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Locale;

/** Esegue il conteggio e assegna un punto per ogni numero stampato. */
public class Giocatore implements Runnable {
    private final String nome;
    private final int numero;
    private final String parola;
    private int punteggio;

    public Giocatore(String nome, int numero, String parola) {
        this.nome = nome;
        this.numero = numero;
        this.parola = parola;
    }

    /** Esegue la giocata e misura la durata del thread. */
    @Override
    public void run() {
        long inizio = System.nanoTime();
        mostraThread(Thread.currentThread());
        try {
            gioca();
            comunica();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println(nome + ": conteggio interrotto.");
        } catch (GeneralSecurityException e) {
            System.err.println(nome + ": errore di cifratura: " + e.getMessage());
        } catch (IOException e) {
            System.err.println(nome + ": impossibile salvare il risultato: " + e.getMessage());
        } finally {
            System.out.println(nome + " ha impiegato "
                    + (System.nanoTime() - inizio) / 1_000_000 + " ms");
        }
    }

    private void gioca() throws InterruptedException {
        for (int i = 0; i < numero; i++) {
            // Il numero scelto compare nel riepilogo, dopo il salvataggio.
            if (i + 1 < numero) {
                System.out.println(nome + ": " + (i + 1));
            }
            punteggio++;
            Thread.yield();
            Thread.sleep(2000);
        }
    }

    /** Salva il risultato prima di mostrarlo. */
    private void comunica() throws GeneralSecurityException, IOException {
        Cifratura cifratura = new Cifratura();
        String parolaCifrata = cifratura.cifra(parola.toUpperCase(Locale.ROOT));
        String risultato = "Numero: " + numero + " | Punteggio: " + punteggio
                + " | Parola cifrata: " + parolaCifrata;

        GestoreFile.salva(Thread.currentThread().getId(), risultato);
        System.out.println(nome + " | " + risultato);
    }

    /** Mostra lo stato del thread nel momento in cui viene letto. */
    static void mostraThread(Thread thread) {
        System.out.println("Thread " + thread.getId() + " | Nome: " + thread.getName()
                + " | Priorità: " + thread.getPriority() + " | Stato: " + thread.getState());
    }
}
