package giocanumeri;

import java.util.Locale;

/** Esegue il conteggio e assegna un punto per ogni numero stampato. */
public class Giocatore extends Thread {
    private final String nome;
    private final int numero;
    private final String parola;
    private int punteggio;

    public Giocatore(String nome, int numero, String parola) {
        super(nome);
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
        } finally {
            System.out.println(nome + " ha impiegato "
                    + (System.nanoTime() - inizio) / 1_000_000 + " ms");
        }
    }

    private void gioca() throws InterruptedException {
        for (int i = 0; i < numero; i++) {
            System.out.println(nome + ": " + (i + 1));
            punteggio++;
            Thread.yield();
            Thread.sleep(2000);
        }
    }

    private void comunica() {
        System.out.println(nome + " | Numero: " + numero + " | Punteggio: " + punteggio
                + " | Parola: " + parola.toUpperCase(Locale.ROOT));
    }

    /** Mostra lo stato del thread nel momento in cui viene letto. */
    static void mostraThread(Thread thread) {
        System.out.println("Thread " + thread.getId() + " | Nome: " + thread.getName()
                + " | Priorità: " + thread.getPriority() + " | Stato: " + thread.getState());
    }
}
