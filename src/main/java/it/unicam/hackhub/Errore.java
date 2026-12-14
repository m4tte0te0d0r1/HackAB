package it.unicam.hackhub;

public class Errore extends RuntimeException {
    public enum Tipo { DATI, ACCESSO, VIETATO, ASSENTE, CONFLITTO, ESTERNO }

    public final Tipo tipo;

    public Errore(Tipo tipo, String messaggio) {
        super(messaggio);
        this.tipo = tipo;
    }

    public static void verifica(boolean valido, Tipo tipo, String messaggio) {
        if (!valido) throw new Errore(tipo, messaggio);
    }

    public static String testo(String valore, int limite) {
        verifica(valore != null && !valore.isBlank() && valore.strip().length() <= limite,
                Tipo.DATI, "Testo obbligatorio, massimo " + limite + " caratteri");
        return valore.strip();
    }
}
