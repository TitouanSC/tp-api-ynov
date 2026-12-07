package fr.ynov.catalogue.dto;

import fr.ynov.catalogue.model.StatutProduit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// Contrat d'entree : le client ne peut pas fixer id, date de creation ni version
public record ProduitRequest(
        @NotBlank @Size(max = 200) String nom,
        @NotBlank @Size(max = 50) String reference,
        @NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal prixUnitaire,
        @NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal prixAchat,
        @PositiveOrZero int stock,
        @NotBlank @Size(max = 100) String categorie,
        StatutProduit statut // Optionnel : deduit du stock s'il est absent
) {
}
