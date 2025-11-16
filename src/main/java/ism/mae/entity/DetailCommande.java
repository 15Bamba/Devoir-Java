package ism.mae.entity;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@ToString
public class DetailCommande {
    private int id;
    private double quantite;
    private double prixUnitaire;
    private Produit produit;
    private Commande commande;
    
    /**
     * Calcule le sous-total de cette ligne de commande
     * @return quantite * prixUnitaire
     */
    public double getSousTotal() {
        return quantite * prixUnitaire;
    }
}