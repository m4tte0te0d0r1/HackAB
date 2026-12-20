package it.unicam.hackhub.messaggi;

import it.unicam.hackhub.eventi.Hackathon;
import it.unicam.hackhub.utenti.Utente;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import java.time.Instant;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SMTPNotifierTest {
    @Test
    void avvisoPersonaleSenzaTestoRiservato() {
        var sender = mock(JavaMailSender.class);
        var notifier = new SMTPNotifier(sender, "noreply@example.org");
        var evento = mock(Hackathon.class);
        when(evento.nome()).thenReturn("Gara Test");
        var a = new Utente("Ada", "Test", "ada", "ada@example.org", "hash");
        var b = new Utente("Leo", "Test", "leo", "leo@example.org", "hash");
        var mittente = new Utente("Mia", "Test", "mia", "mia@example.org", "hash");
        var messaggio = new Messaggio(mittente, evento, Set.of(a, b), "Testo riservato", Instant.EPOCH);
        notifier.onMessaggio(messaggio, a);
        var avviso = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(sender).send(avviso.capture());
        var mail = avviso.getValue();
        assertArrayEquals(new String[]{a.email()}, mail.getTo());
        assertNull(mail.getCc());
        assertNull(mail.getBcc());
        assertEquals("noreply@example.org", mail.getFrom());
        assertTrue(mail.getText().contains(evento.nome()));
        assertFalse(mail.getText().contains(messaggio.contenuto));
        assertFalse(mail.getText().contains(b.email()));
    }
}
