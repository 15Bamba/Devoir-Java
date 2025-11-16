package ism.mae.repository;

import java.util.List;
import java.util.Optional;
import ism.mae.entity.Commande;
import ism.mae.entity.DetailCommande;

public interface CommandeRepository {
    /**
     * Insère une commande et retourne l'ID généré
     * @param commande
     * @return ID de la commande créée
     */
    int insertCommande(Commande commande);
    
    /**
     * Insère un détail de commande
     * @param detail
     * @return true si l'insertion réussit
     */
    boolean insertDetailCommande(DetailCommande detail);
    
    /**
     * Récupère toutes les commandes
     * @return Liste des commandes
     */
    List<Commande> findAllCommandes();
    
    /**
     * Trouve une commande par son ID
     * @param id
     * @return Optional de Commande
     */
    Optional<Commande> findCommandeById(int id);
    
    /**
     * Récupère les détails d'une commande
     * @param commandeId
     * @return Liste des détails de commande
     */
    List<DetailCommande> findDetailsByCommandeId(int commandeId);
}