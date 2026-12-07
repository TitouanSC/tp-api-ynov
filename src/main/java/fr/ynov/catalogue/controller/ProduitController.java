package fr.ynov.catalogue.controller;

import fr.ynov.catalogue.dto.ProduitRequest;
import fr.ynov.catalogue.dto.ProduitResponse;
import fr.ynov.catalogue.dto.SortieStockRequest;
import fr.ynov.catalogue.dto.StatistiquesResponse;
import fr.ynov.catalogue.service.ProduitService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Set;

// Une ressource "produits" versionnee, manipulee avec les verbes HTTP standards
@RestController
@RequestMapping("/api/v1/produits")
public class ProduitController {

    // Champs triables autorises : empeche de trier sur une donnee cachee comme le prix d'achat
    private static final Set<String> TRIS_AUTORISES = Set.of("id", "nom", "reference", "prixUnitaire", "stock", "categorie", "dateCreation");

    private final ProduitService service;

    public ProduitController(ProduitService service) {
        this.service = service;
    }

    // Liste paginee, filtrable par query params (remplace getAll et searchProduits)
    @GetMapping
    public Page<ProduitResponse> lister(@RequestParam(required = false) String categorie,
                                        @RequestParam(required = false) String q,
                                        @PageableDefault(sort = "id") Pageable pageable) {
        pageable.getSort().forEach(ordre -> {
            if (!TRIS_AUTORISES.contains(ordre.getProperty())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Champ de tri inconnu : " + ordre.getProperty());
            }
        });
        return service.rechercher(categorie, q, pageable);
    }

    @GetMapping("/{id}")
    public ProduitResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    // 201 Created + en-tete Location vers la ressource creee
    @PostMapping
    public ResponseEntity<ProduitResponse> creer(@Valid @RequestBody ProduitRequest demande) {
        ProduitResponse cree = service.creer(demande);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(cree.id()).toUri();
        return ResponseEntity.created(location).body(cree);
    }

    // PUT idempotent : l'id vient de l'URL, jamais du corps
    @PutMapping("/{id}")
    public ProduitResponse modifier(@PathVariable Long id, @Valid @RequestBody ProduitRequest demande) {
        return service.modifier(id, demande);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    // Action metier modelisee en sous-ressource POST (plus jamais un GET qui modifie)
    @PostMapping("/{id}/sorties-stock")
    public ProduitResponse sortirDuStock(@PathVariable Long id, @Valid @RequestBody SortieStockRequest demande) {
        return service.sortirDuStock(id, demande.quantite());
    }

    // Statistiques separees des donnees, sans configuration technique
    @GetMapping("/statistiques")
    public StatistiquesResponse statistiques() {
        return service.statistiques();
    }
}
