package ism.mae.service;

import java.util.List;
import java.util.Optional;
import ism.mae.entity.Commande;
import ism.mae.entity.DetailCommande;

public interface CommandeService {
    /**
     * Enregistre une commande avec ses détails et met à jour le stock
     * @param commande
     * @return true si l'enregistrement réussit
     */
    boolean enregistrerCommande(Commande commande);
    
    /**
     * Récupère toutes les commandes
     * @return Liste des commandes
     */
    List<Commande> getAllCommandes();
    
    /**
     * Trouve une commande par son ID avec ses détails
     * @param id
     * @return Optional de Commande
     */
    Optional<Commande> getCommandeById(int id);
    
    /**
     * Récupère les détails d'une commande
     * @param commandeId
     * @return Liste des détails de commande
     */
    List<DetailCommande> getDetailsCommande(int commandeId);
}