package fr.ynov.catalogue.exception;

// Levee quand on tente de sortir plus que le stock disponible (traduite en 409)
public class StockInsuffisantException extends RuntimeException {

    public StockInsuffisantException(int demande, int disponible) {
        super("Stock insuffisant : " + demande + " demande(s), " + disponible + " disponible(s)");
    }
}
