package tn.esprit.nomprenomclasse3.exception;

/** Levée quand un identifiant n'existe pas en base (HTTP 404). */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String ressource, Long id) {
        super(ressource + " introuvable : " + id);
    }
}
