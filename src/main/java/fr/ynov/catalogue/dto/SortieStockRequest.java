package fr.ynov.catalogue.dto;

import jakarta.validation.constraints.Positive;

// Une quantite negative ne peut plus servir a augmenter le stock en douce
public record SortieStockRequest(@Positive int quantite) {
}
