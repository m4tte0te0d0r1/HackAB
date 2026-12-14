package it.unicam.hackhub.eventi;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Set;

import static it.unicam.hackhub.Errore.*;
import static it.unicam.hackhub.Errore.Tipo.DATI;

public class LinkValidator implements SottomissioneValidator {
    public boolean supports(TipoFormato formato) { return formato == TipoFormato.LINK; }

    public void validate(Sottomissione.Dati dati) {
        verifica(dati.file() == null && valido(dati.link()), DATI, "Indicare solo un URL HTTP o HTTPS");
    }

    private boolean valido(String link) {
        if (link == null || link.length() > 2000) return false;
        try {
            URI uri = new URI(link);
            return uri.isAbsolute() && uri.getHost() != null && uri.getUserInfo() == null
                    && Set.of("https", "http").contains(uri.getScheme());
        } catch (URISyntaxException e) {
            return false;
        }
    }
}
