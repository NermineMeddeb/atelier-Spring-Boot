package tn.esprit.autoloc.exception;

public class ResourceNotFoundException extends RuntimeException {

    // Utilisé quand on cherche par id : new ResourceNotFoundException("Vehicule",
    // 5L)
    public ResourceNotFoundException(String ressource, Long id) {
        super(ressource + " introuvable avec l'identifiant " + id);
    }

    // Utilisé quand on cherche sans id (nom/prénom, dates, immatriculation) : new
    // ResourceNotFoundException("Client")
    public ResourceNotFoundException(String ressource) {
        super(ressource + " introuvable");
    }
}