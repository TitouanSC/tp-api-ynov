package fr.ynov.catalogue.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.stream.Collectors;

// Point unique de traduction des exceptions en reponses HTTP au format RFC 9457
@RestControllerAdvice
public class GestionnaireErreurs extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GestionnaireErreurs.class);

    @ExceptionHandler(ProduitIntrouvableException.class)
    ProblemDetail introuvable(ProduitIntrouvableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ReferenceDejaUtiliseeException.class)
    ProblemDetail referenceEnDouble(ReferenceDejaUtiliseeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(StockInsuffisantException.class)
    ProblemDetail stockInsuffisant(StockInsuffisantException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    // Filet de securite si deux creations simultanees passent la verification de reference
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail contrainteViolee() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Donnees en conflit avec un produit existant");
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail modificationConcurrente() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Le produit a ete modifie entre-temps, rechargez-le");
    }

    // Erreur inattendue : on journalise le detail cote serveur et on renvoie un message neutre
    @ExceptionHandler(Exception.class)
    ProblemDetail erreurInterne(Exception e) {
        LOG.error("Erreur non geree", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne");
    }

    // Erreurs de validation : on liste les champs invalides pour aider le client
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Donnees invalides");
        Map<String, String> champs = e.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField, f -> String.valueOf(f.getDefaultMessage()), (a, b) -> a));
        probleme.setProperty("erreurs", champs);
        return ResponseEntity.badRequest().body(probleme);
    }
}
