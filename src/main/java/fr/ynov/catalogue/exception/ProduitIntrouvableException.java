package fr.ynov.catalogue.exception;

// Levee quand l'id demande n'existe pas (traduite en 404)
public class ProduitIntrouvableException extends RuntimeException {

    public ProduitIntrouvableException(Long id) {
        super("Aucun produit avec l'id " + id);
    }
}
