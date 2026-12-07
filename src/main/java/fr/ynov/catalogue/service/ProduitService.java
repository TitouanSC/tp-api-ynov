package fr.ynov.catalogue.service;

import fr.ynov.catalogue.dto.ProduitRequest;
import fr.ynov.catalogue.dto.ProduitResponse;
import fr.ynov.catalogue.dto.StatistiquesResponse;
import fr.ynov.catalogue.exception.ProduitIntrouvableException;
import fr.ynov.catalogue.exception.ReferenceDejaUtiliseeException;
import fr.ynov.catalogue.model.Produit;
import fr.ynov.catalogue.repository.ProduitRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Logique metier seule : aucune notion HTTP (ResponseEntity, Map...) ici
@Service
@Transactional(readOnly = true)
public class ProduitService {

    private final ProduitRepository repository;

    // Injection par constructeur : dependance immuable et facile a tester
    public ProduitService(ProduitRepository repository) {
        this.repository = repository;
    }

    public Page<ProduitResponse> rechercher(String categorie, String motCle, Pageable pageable) {
        return repository.rechercher(vide(categorie), vide(motCle), pageable).map(ProduitResponse::depuis);
    }

    public ProduitResponse trouver(Long id) {
        return ProduitResponse.depuis(charger(id));
    }

    @Transactional
    public ProduitResponse creer(ProduitRequest demande) {
        if (repository.existsByReference(demande.reference())) {
            throw new ReferenceDejaUtiliseeException(demande.reference());
        }
        Produit produit = new Produit(demande.nom(), demande.reference(), demande.prixUnitaire(), demande.prixAchat(),
                demande.stock(), demande.categorie(), demande.statut());
        return ProduitResponse.depuis(repository.saveAndFlush(produit));
    }

    @Transactional
    public ProduitResponse modifier(Long id, ProduitRequest demande) {
        Produit produit = charger(id);
        if (repository.existsByReferenceAndIdNot(demande.reference(), id)) {
            throw new ReferenceDejaUtiliseeException(demande.reference());
        }
        produit.modifier(demande.nom(), demande.reference(), demande.prixUnitaire(), demande.prixAchat(),
                demande.stock(), demande.categorie(), demande.statut());
        return ProduitResponse.depuis(repository.saveAndFlush(produit));
    }

    @Transactional
    public void supprimer(Long id) {
        repository.delete(charger(id));
    }

    @Transactional
    public ProduitResponse sortirDuStock(Long id, int quantite) {
        Produit produit = repository.findByIdPourMiseAJour(id).orElseThrow(() -> new ProduitIntrouvableException(id));
        produit.retirerDuStock(quantite);
        return ProduitResponse.depuis(produit);
    }

    public StatistiquesResponse statistiques() {
        return new StatistiquesResponse(repository.count(), repository.valeurStockAuPrixAchat());
    }

    private Produit charger(Long id) {
        return repository.findById(id).orElseThrow(() -> new ProduitIntrouvableException(id));
    }

    // Un filtre vide ("") est traite comme absent
    private static String vide(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }
}
