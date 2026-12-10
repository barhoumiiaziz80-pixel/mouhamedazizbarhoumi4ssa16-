package tn.esprit.nomprenomclasse3.exception;

/** Levée quand une règle de gestion est violée (HTTP 409). */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
