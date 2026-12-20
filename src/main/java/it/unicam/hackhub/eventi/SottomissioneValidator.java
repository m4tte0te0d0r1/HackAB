package it.unicam.hackhub.eventi;

public interface SottomissioneValidator {
    boolean supports(TipoFormato formato);
    void validate(Sottomissione.Dati dati);
}
