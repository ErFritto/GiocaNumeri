package giocanumeri_sicuro;

import java.util.Scanner;

/** Legge le scelte e avvia i due giocatori. */
public class GiocaNumeri {
    /** Esegue una partita e attende la fine di entrambi i giocatori. */
    public static void main(String[] args) {
        System.out.println("Benvenuto");
        try (Scanner input = new Scanner(System.in)) {
            Thread g1 = leggiGiocatore(input, "gigi");
            if (g1 == null) {
                return;
            }
            Thread g2 = leggiGiocatore(input, "guizo");
            if (g2 == null) {
                return;
            }

            try {
                long inizio = System.nanoTime();
                Giocatore.mostraThread(Thread.currentThread());
                g1.start();
                Thread.sleep(5000);
                g2.start();
                g1.join();
                g2.join();
                System.out.println("Tempo di gioco: " + (System.nanoTime() - inizio) / 1_000_000 + " ms");
                System.out.println("Fine gioco!");
            } catch (InterruptedException e) {
                g1.interrupt();
                g2.interrupt();
                Thread.currentThread().interrupt();
                System.err.println("Attesa della partita interrotta.");
            }
        }
    }

    /** Legge da un solo scanner prima di avviare i thread. */
    private static Thread leggiGiocatore(Scanner input, String nome) {
        int numero;
        while (true) {
            System.out.print(nome + ", inserisci un numero positivo: ");
            if (!input.hasNextLine()) {
                System.err.println("Input terminato: partita annullata.");
                return null;
            }
            try {
                numero = Integer.parseInt(input.nextLine().trim());
                if (numero > 0) {
                    break;
                }
            } catch (NumberFormatException e) {
                // Anche un numero fuori dall'intervallo di int viene rifiutato.
            }
            System.err.println("Inserisci un numero intero maggiore di zero.");
        }

        while (true) {
            System.out.print(nome + ", inserisci una parola: ");
            if (!input.hasNextLine()) {
                System.err.println("Input terminato: partita annullata.");
                return null;
            }
            String parola = input.nextLine().trim();
            if (!parola.isEmpty() && parola.codePoints().allMatch(Character::isLetter)) {
                return new Thread(new Giocatore(nome, numero, parola), nome);
            }
            System.err.println("Inserisci una sola parola, composta da lettere.");
        }
    }
}
