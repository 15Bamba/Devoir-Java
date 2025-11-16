package ism.mae.service.impl;

import java.util.List;
import java.util.Optional;
import ism.mae.entity.Commande;
import ism.mae.entity.DetailCommande;
import ism.mae.repository.CommandeRepository;
import ism.mae.repository.ProduitRepository;
import ism.mae.service.CommandeService;

public class CommandeServiceImpl implements CommandeService {
    
    // Couplage Faible ==> OCP
    private CommandeRepository commandeRepository;
    private ProduitRepository produitRepository;
    
    // Dependency Injection
    public CommandeServiceImpl(CommandeRepository commandeRepository, ProduitRepository produitRepository) {
        this.commandeRepository = commandeRepository;
        this.produitRepository = produitRepository;
    }

    @Override
    public boolean enregistrerCommande(Commande commande) {
        // Étape 1 : Insérer la commande
        int commandeId = commandeRepository.insertCommande(commande);
        if (commandeId == 0) {
            System.out.println("Erreur lors de l'insertion de la commande");
            return false;
        }
        
        // Mettre à jour l'ID de la commande
        commande.setId(commandeId);
        
        // Étape 2 : Insérer les détails et mettre à jour le stock
        for (DetailCommande detail : commande.getDetails()) {
            detail.setCommande(commande);
            
            // Insérer le détail
            if (!commandeRepository.insertDetailCommande(detail)) {
                System.out.println("Erreur lors de l'insertion du détail pour le produit : " + detail.getProduit().getName());
                return false;
            }
            
            // Mettre à jour le stock
            double nouvelleQuantite = detail.getProduit().getQteStock() - detail.getQuantite();
            if (!produitRepository.updateStock(detail.getProduit().getId(), nouvelleQuantite)) {
                System.out.println("Erreur lors de la mise à jour du stock pour le produit : " + detail.getProduit().getName());
                return false;
            }
        }
        
        return true;
    }

    @Override
    public List<Commande> getAllCommandes() {
        return commandeRepository.findAllCommandes();
    }

    @Override
    public Optional<Commande> getCommandeById(int id) {
        Optional<Commande> commandeOpt = commandeRepository.findCommandeById(id);
        if (commandeOpt.isPresent()) {
            Commande commande = commandeOpt.get();
            // Charger les détails de la commande
            List<DetailCommande> details = commandeRepository.findDetailsByCommandeId(id);
            details.forEach(commande::addDetail);
        }
        return commandeOpt;
    }

    @Override
    public List<DetailCommande> getDetailsCommande(int commandeId) {
        return commandeRepository.findDetailsByCommandeId(commandeId);
    }
}