package ism.mae.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@ToString(exclude = {"details"})
public class Commande {
    private int id;
    private LocalDateTime dateCommande;
    private double montantTotal;
    private User boutiquier;
    
    @Setter(AccessLevel.NONE)
    @Builder.Default
    private ArrayList<DetailCommande> details = new ArrayList<>();
    
    /**
     * Ajoute un détail à la commande et recalcule le montant total
     * @param detail
     */
    public void addDetail(DetailCommande detail) {
        this.details.add(detail);
        calculerMontantTotal();
    }
    
    /**
     * Calcule le montant total de la commande
     */
    private void calculerMontantTotal() {
        this.montantTotal = details.stream()
            .mapToDouble(d -> d.getQuantite() * d.getPrixUnitaire())
            .sum();
    }
    
    /**
     * Retourne le nombre d'articles dans la commande
     * @return nombre de lignes de détail
     */
    public int getNombreArticles() {
        return details.size();
    }
    
    /**
     * Retourne la quantité totale d'articles
     * @return somme des quantités
     */
    public double getQuantiteTotale() {
        return details.stream()
            .mapToDouble(DetailCommande::getQuantite)
            .sum();
    }
}