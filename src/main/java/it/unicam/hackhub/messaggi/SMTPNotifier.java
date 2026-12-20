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
        var avviso = new SimpleMailMessage();
        avviso.setFrom(fromMail);
        avviso.setTo(destinatario.email());
        avviso.setSubject("HackHub | Nuova comunicazione");
        avviso.setText("Hai una nuova comunicazione nella casella HackHub per l'evento "
                + messaggio.hackathon.nome() + ". Accedi alla piattaforma per leggerla.");
        mailSender.send(avviso);
    }
}
