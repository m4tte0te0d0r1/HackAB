package it.unicam.hackhub.messaggi;

import it.unicam.hackhub.utenti.Utente;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@Profile("!demo")
@ConditionalOnProperty(name = "hackhub.smtp.attivo", havingValue = "true")
class SMTPNotifier implements MessaggioObserver {
    private final JavaMailSender mailSender;
    private final String fromMail;

    SMTPNotifier(JavaMailSender mailSender, @Value("${hackhub.smtp.mittente}") String fromMail) {
        this.mailSender = mailSender;
        this.fromMail = fromMail;
    }

    @Override
    public void onMessaggio(Messaggio messaggio, Utente destinatario) {
        boolean supporto = messaggio.categoriaMessaggio == CategoriaMessaggio.RICHIESTA_SUPPORTO;
        String tipo = supporto ? "richiesta di supporto" : "comunicazione";
        invia(destinatario, "Nuova " + tipo, "Hai una nuova " + tipo + " per l'evento "
                + messaggio.hackathon.nome() + ". Accedi alla piattaforma per leggerla.");
    }

    @Override
    public void onDisservizio(String evento, Utente organizzatore) {
        invia(organizzatore, "Supporto non disponibile",
                "Registrazione di una richiesta di supporto fallita per l'evento " + evento + ".");
    }

    private void invia(Utente destinatario, String oggetto, String testo) {
        var avviso = new SimpleMailMessage();
        avviso.setFrom(fromMail);
        avviso.setTo(destinatario.email());
        avviso.setSubject("HackHub | " + oggetto);
        avviso.setText(testo);
        mailSender.send(avviso);
    }
}
