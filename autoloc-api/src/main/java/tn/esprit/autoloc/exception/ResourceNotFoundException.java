package tn.esprit.autoloc.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String ressource, String id) {
        super(ressource + " introuvable avec l'identifiant " + id);

    }

    public ResourceNotFoundException(String ressource, String field, String value) {
        super(ressource + " introuvable avec " + field + "'" + value + "'");

    }

}