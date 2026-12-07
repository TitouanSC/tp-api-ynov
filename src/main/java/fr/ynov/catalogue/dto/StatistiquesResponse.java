package fr.ynov.catalogue.dto;

import java.math.BigDecimal;

// Statistiques seules : plus aucune information d'infrastructure exposee
public record StatistiquesResponse(long nombreProduits, BigDecimal valeurStockAuPrixAchat) {
}
