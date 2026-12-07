package fr.ynov.catalogue.model;

import fr.ynov.catalogue.exception.StockInsuffisantException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version // Verrouillage optimiste : evite d'ecraser une modification concurrente
    private Long version;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false, unique = true) // Une reference identifie un seul produit
    private String reference;

    @Column(nullable = false, precision = 10, scale = 2) // BigDecimal : pas d'erreur d'arrondi sur l'argent
    private BigDecimal prixUnitaire;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixAchat;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false)
    private String categorie;

    @CreationTimestamp // Date fixee par le serveur, jamais par le client
    @Column(nullable = false, updatable = false)
    private Instant dateCreation;

    @Enumerated(EnumType.STRING) // Stocke "EN_VENTE" plutot qu'un ordinal fragile
    @Column(nullable = false)
    private StatutProduit statut;

    protected Produit() {
        // Constructeur requis par JPA
    }

    public Produit(String nom, String reference, BigDecimal prixUnitaire, BigDecimal prixAchat, int stock,
                   String categorie, StatutProduit statut) {
        this.nom = nom;
        this.reference = reference;
        this.prixUnitaire = prixUnitaire;
        this.prixAchat = prixAchat;
        this.stock = stock;
        this.categorie = categorie;
        this.statut = statut;
        synchroniserStatut();
    }

    // Met a jour les champs modifiables en une seule operation coherente
    public void modifier(String nom, String reference, BigDecimal prixUnitaire, BigDecimal prixAchat, int stock,
                         String categorie, StatutProduit statut) {
        this.nom = nom;
        this.reference = reference;
        this.prixUnitaire = prixUnitaire;
        this.prixAchat = prixAchat;
        this.stock = stock;
        this.categorie = categorie;
        this.statut = statut;
        synchroniserStatut();
    }

    // Regle metier du stock : jamais negatif, le statut suit la quantite restante
    public void retirerDuStock(int quantite) {
        if (quantite > stock) {
            throw new StockInsuffisantException(quantite, stock);
        }
        this.stock -= quantite;
        synchroniserStatut();
    }

    // Un produit sans stock est epuise, sauf s'il a ete retire du catalogue
    private void synchroniserStatut() {
        if (statut == StatutProduit.RETIRE) {
            return;
        }
        statut = stock == 0 ? StatutProduit.EPUISE : StatutProduit.EN_VENTE;
    }

    public Long getId() {
        return id;
    }

    public Long getVersion() {
        return version;
    }

    public String getNom() {
        return nom;
    }

    public String getReference() {
        return reference;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public BigDecimal getPrixAchat() {
        return prixAchat;
    }

    public int getStock() {
        return stock;
    }

    public String getCategorie() {
        return categorie;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }

    public StatutProduit getStatut() {
        return statut;
    }
}
