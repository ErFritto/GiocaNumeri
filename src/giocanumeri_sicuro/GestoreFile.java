package giocanumeri_sicuro;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Salva il risultato del giocatore nel file giornaliero. */
public final class GestoreFile {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("ddMMyyyy");

    private GestoreFile() {
    }

    /** Aggiunge una riga per conservare eventuali partite precedenti. */
    public static void salva(long idGiocatore, String risultato) throws IOException {
        String data = LocalDate.now().format(FORMATO_DATA);
        Path percorso = Path.of(idGiocatore + " - gioco del " + data + ".txt");
        Files.writeString(percorso, risultato + System.lineSeparator(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
