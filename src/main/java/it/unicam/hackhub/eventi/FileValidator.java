package it.unicam.hackhub.eventi;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.DATI;

public class FileValidator implements SottomissioneValidator {
    public boolean supports(TipoFormato formato) {
        return formato == TipoFormato.PDF || formato == TipoFormato.ZIP;
    }

    public void validate(Sottomissione.Dati dati) {
        byte[] file = dati.file();
        verifica(dati.link() == null && file != null && file.length <= 5 * 1024 * 1024,
                DATI, "Indicare solo un file di massimo 5 MiB");
        byte[] firma = dati.formato() == TipoFormato.PDF
                ? "%PDF-".getBytes(StandardCharsets.US_ASCII) : new byte[]{80, 75, 3, 4};
        verifica(file.length > firma.length && Arrays.equals(firma, Arrays.copyOf(file, firma.length)),
                DATI, "Intestazione del file incompatibile con il formato");
    }
}
