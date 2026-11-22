package giocanumeri2;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Salva il risultato del giocatore nel file giornaliero. */
public class GestoreFile {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("ddMMyyyy");

    /** Aggiunge una riga per conservare eventuali partite precedenti. */
    public static void salva(long idGiocatore, String risultato) throws IOException {
        String data = LocalDate.now().format(FORMATO_DATA);
        Path percorso = Paths.get(idGiocatore + " - gioco del " + data + ".txt");
        byte[] riga = (risultato + System.lineSeparator()).getBytes(StandardCharsets.UTF_8);
        Files.write(percorso, riga, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
