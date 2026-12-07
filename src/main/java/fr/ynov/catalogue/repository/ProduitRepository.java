package fr.ynov.catalogue.repository;

import fr.ynov.catalogue.model.Produit;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    boolean existsByReference(String reference);

    boolean existsByReferenceAndIdNot(String reference, Long id);

    // Filtrage fait par la base (et pagine) au lieu de charger toute la table en memoire
    @Query("""
            select p from Produit p
            where (:categorie is null or p.categorie = :categorie)
              and (:motCle is null or lower(p.nom) like lower(concat('%', :motCle, '%')))
            """)
    Page<Produit> rechercher(@Param("categorie") String categorie, @Param("motCle") String motCle, Pageable pageable);

    // Verrou en ecriture : deux sorties de stock simultanees ne peuvent plus se marcher dessus
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produit p where p.id = :id")
    Optional<Produit> findByIdPourMiseAJour(@Param("id") Long id);

    // Agregation calculee en SQL plutot qu'en boucle Java
    @Query("select coalesce(sum(p.prixAchat * p.stock), 0) from Produit p")
    BigDecimal valeurStockAuPrixAchat();
}
