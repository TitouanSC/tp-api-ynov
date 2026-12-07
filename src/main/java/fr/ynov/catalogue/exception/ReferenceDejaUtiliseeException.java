package fr.ynov.catalogue.exception;

// Levee quand la reference est deja prise par un autre produit (traduite en 409)
public class ReferenceDejaUtiliseeException extends RuntimeException {

    public ReferenceDejaUtiliseeException(String reference) {
        super("La reference " + reference + " est deja utilisee");
    }
}
