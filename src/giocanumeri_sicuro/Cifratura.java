package giocanumeri_sicuro;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Cifra le parole con AES-GCM e una chiave generata per il giocatore. */
public class Cifratura {
    private static final SecureRandom CASUALE = new SecureRandom();
    private static final Base64.Encoder BASE64 = Base64.getEncoder();

    private final SecretKey chiave;

    public Cifratura() throws GeneralSecurityException {
        KeyGenerator generatore = KeyGenerator.getInstance("AES");
        generatore.init(128);
        chiave = generatore.generateKey();
    }

    /** Restituisce il vettore di inizializzazione e il testo cifrato in Base64. */
    public String cifra(String parola) throws GeneralSecurityException {
        byte[] vettore = new byte[12];
        CASUALE.nextBytes(vettore);

        Cipher cifrario = Cipher.getInstance("AES/GCM/NoPadding");
        cifrario.init(Cipher.ENCRYPT_MODE, chiave, new GCMParameterSpec(128, vettore));
        byte[] cifrato = cifrario.doFinal(parola.getBytes(StandardCharsets.UTF_8));

        return BASE64.encodeToString(vettore) + ":" + BASE64.encodeToString(cifrato);
    }
}
