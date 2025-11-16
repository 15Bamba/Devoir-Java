package ism.mae.views;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import ism.mae.entity.Commande;
import ism.mae.entity.DetailCommande;
import ism.mae.entity.Produit;
import ism.mae.entity.User;
import ism.mae.service.CommandeService;
import ism.mae.service.ProduitService;

public class BoutiquierView {
    private CommandeService commandeService;
    private ProduitService produitService;
    private Scanner scanner = new Scanner(System.in);
    private User boutiquier;
    
    public BoutiquierView(CommandeService commandeService, ProduitService produitService, User boutiquier) {
        this.commandeService = commandeService;
        this.produitService = produitService;
        this.boutiquier = boutiquier;
    }
    
    /**
     * Permet de saisir une nouvelle commande
     * @return Commande créée ou null si annulée
     */
    public Commande saisieCommande() {
        List<Produit> produits = produitService.getAllProduits();
        if (produits.isEmpty()) {
            System.out.println("❌ Aucun produit disponible pour créer une commande");
            return null;
        }
        
        System.out.println("\n========================================");
        System.out.println("       📦 NOUVELLE COMMANDE");
        System.out.println("========================================");
        
        Commande commande = Commande.builder()
            .dateCommande(LocalDateTime.now())
            .boutiquier(boutiquier)
            .montantTotal(0)
            .build();
        
        String continuer = null;
        do {
            // Afficher les produits disponibles
            System.out.println("\n--- Produits disponibles ---");
            System.out.println("┌──────┬─────────────────────────────┬──────────────┬──────────────┐");
            System.out.println("│  N°  │         Produit             │    Stock     │     Prix     │");
            System.out.println("├──────┼─────────────────────────────┼──────────────┼──────────────┤");
            
            for (int i = 0; i < produits.size(); i++) {
                Produit p = produits.get(i);
                System.out.printf("│ %-4d │ %-27s │ %12.2f │ %12.2f │%n",
                    (i + 1), 
                    truncate(p.getName(), 27), 
                    p.getQteStock(), 
                    p.getPu());
            }
            System.out.println("└──────┴─────────────────────────────┴──────────────┴──────────────┘");
            
            System.out.print("\n🔢 Choisissez un produit (numéro) : ");
            int choixProduit = scanner.nextInt();
            scanner.nextLine();
            
            if (choixProduit < 1 || choixProduit > produits.size()) {
                System.out.println("❌ Choix invalide");
                continue;
            }
            
            Produit produitChoisi = produits.get(choixProduit - 1);
            
            System.out.print("📊 Quantité : ");
            double quantite = scanner.nextDouble();
            scanner.nextLine();
            
            // Validations
            if (quantite <= 0) {
                System.out.println("❌ La quantité doit être positive");
                continue;
            }
            
            if (quantite > produitChoisi.getQteStock()) {
                System.out.println("❌ Stock insuffisant ! Stock disponible : " + produitChoisi.getQteStock());
                continue;
            }
            
            // Créer le détail
            DetailCommande detail = DetailCommande.builder()
                .quantite(quantite)
                .prixUnitaire(produitChoisi.getPu())
                .produit(produitChoisi)
                .build();
            
            commande.addDetail(detail);
            
            System.out.println("✅ Article ajouté : " + produitChoisi.getName() + 
                             " x " + String.format("%.2f", quantite) + 
                             " = " + String.format("%.2f", quantite * produitChoisi.getPu()) + " FCFA");
            
            System.out.print("\n➕ Ajouter un autre produit ? (o/n) : ");
            continuer = scanner.nextLine();
            
        } while (continuer.equalsIgnoreCase("o"));
        
        if (commande.getDetails().isEmpty()) {
            System.out.println("❌ Aucun article dans la commande");
            return null;
        }
        
        // Résumé de la commande
        afficherResume(commande);
        
        System.out.print("\n💾 Confirmer l'enregistrement ? (o/n) : ");
        String confirmation = scanner.nextLine();
        
        if (!confirmation.equalsIgnoreCase("o")) {
            System.out.println("❌ Commande annulée");
            return null;
        }
        
        return commande;
    }
    
    /**
     * Affiche le résumé d'une commande avant validation
     */
    private void afficherResume(Commande commande) {
        System.out.println("\n========================================");
        System.out.println("       📋 RÉSUMÉ DE LA COMMANDE");
        System.out.println("========================================");
        
        for (DetailCommande detail : commande.getDetails()) {
            System.out.printf("• %s x %.2f = %.2f FCFA%n",
                detail.getProduit().getName(),
                detail.getQuantite(),
                detail.getSousTotal()
            );
        }
        
        System.out.println("----------------------------------------");
        System.out.printf("💰 TOTAL : %.2f FCFA%n", commande.getMontantTotal());
        System.out.println("========================================");
    }
    
    /**
     * Affiche la liste de toutes les commandes
     */
    public void afficheCommandes(List<Commande> commandes) {
        if (commandes.isEmpty()) {
            System.out.println("\n❌ Aucune commande trouvée");
            return;
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        System.out.println("\n========================================");
        System.out.println("       📜 LISTE DES COMMANDES");
        System.out.println("========================================");
        System.out.println("┌──────┬───────────────────┬─────────────────────────┬──────────────────┐");
        System.out.println("│  ID  │       Date        │       Boutiquier        │    Montant       │");
        System.out.println("├──────┼───────────────────┼─────────────────────────┼──────────────────┤");
        
        for (Commande cmd : commandes) {
            System.out.printf("│ %-4d │ %-17s │ %-23s │ %14.2f │%n",
                cmd.getId(),
                cmd.getDateCommande().format(formatter),
                truncate(cmd.getBoutiquier().getName(), 23),
                cmd.getMontantTotal()
            );
        }
        
        System.out.println("└──────┴───────────────────┴─────────────────────────┴──────────────────┘");
        System.out.printf("\n📊 Total : %d commande(s)\n", commandes.size());
        System.out.println("========================================\n");
    }
    
    /**
     * Affiche les détails complets d'une commande
     */
    public void afficheDetailsCommande(Commande commande) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        
        System.out.println("\n========================================");
        System.out.println("   🔍 DÉTAILS COMMANDE #" + commande.getId());
        System.out.println("========================================");
        System.out.println("📅 Date    : " + commande.getDateCommande().format(formatter));
        System.out.println("👤 Client  : " + commande.getBoutiquier().getName());
        System.out.println("📦 Articles: " + commande.getNombreArticles());
        System.out.println("========================================");
        
        System.out.println("\n--- 📋 Articles commandés ---");
        System.out.println("┌─────────────────────────────┬──────────┬────────────┬──────────────┐");
        System.out.println("│         Produit             │   Qté    │     PU     │  Sous-total  │");
        System.out.println("├─────────────────────────────┼──────────┼────────────┼──────────────┤");
        
        for (DetailCommande detail : commande.getDetails()) {
            System.out.printf("│ %-27s │ %8.2f │ %10.2f │ %12.2f │%n",
                truncate(detail.getProduit().getName(), 27),
                detail.getQuantite(),
                detail.getPrixUnitaire(),
                detail.getSousTotal()
            );
        }
        
        System.out.println("└─────────────────────────────┴──────────┴────────────┴──────────────┘");
        System.out.println("\n========================================");
        System.out.printf("💰 MONTANT TOTAL : %.2f FCFA\n", commande.getMontantTotal());
        System.out.println("========================================\n");
    }
    
    /**
     * Menu principal du boutiquier
     */
    public int menu() {
        System.out.println("\n========================================");
        System.out.println("       🏪 MENU BOUTIQUIER");
        System.out.println("========================================");
        System.out.println("1 - 📝 Enregistrer une commande");
        System.out.println("2 - 📜 Lister les commandes");
        System.out.println("3 - 🔍 Voir les détails d'une commande");
        System.out.println("4 - 🚪 Quitter");
        System.out.println("========================================");
        System.out.print("👉 Faites votre choix : ");
        return scanner.nextInt();
    }
    
    /**
     * Boucle principale de l'interface boutiquier
     */
    public void main() {
        int choix;
        do {
            choix = menu();
            scanner.nextLine(); // Consommer le retour à la ligne
            
            switch (choix) {
                case 1:
                    // Enregistrer une commande
                    Commande commande = saisieCommande();
                    if (commande != null) {
                        if (commandeService.enregistrerCommande(commande)) {
                            System.out.println("\n✅ ✅ ✅ Commande enregistrée avec succès ! ✅ ✅ ✅");
                            System.out.println("📝 Numéro de commande : #" + commande.getId());
                        } else {
                            System.out.println("\n❌ Erreur lors de l'enregistrement de la commande");
                        }
                    }
                    break;
                    
                case 2:
                    // Lister les commandes
                    List<Commande> commandes = commandeService.getAllCommandes();
                    afficheCommandes(commandes);
                    break;
                    
                case 3:
                    // Voir les détails d'une commande
                    System.out.print("\n🔢 Entrez l'ID de la commande : ");
                    int idCommande = scanner.nextInt();
                    scanner.nextLine();
                    
                    Optional<Commande> cmdOpt = commandeService.getCommandeById(idCommande);
                    if (cmdOpt.isPresent()) {
                        afficheDetailsCommande(cmdOpt.get());
                    } else {
                        System.out.println("\n❌ Commande introuvable (ID: " + idCommande + ")");
                    }
                    break;
                    
                case 4:
                    System.out.println("\n========================================");
                    System.out.println("       👋 Déconnexion...");
                    System.out.println("========================================");
                    break;
                    
                default:
                    System.out.println("\n❌ Choix invalide. Veuillez choisir entre 1 et 4.");
                    break;
            }
            
            // Pause avant de retourner au menu
            if (choix != 4 && choix >= 1 && choix <= 3) {
                System.out.print("\n⏸️  Appuyez sur Entrée pour continuer...");
                scanner.nextLine();
            }
            
        } while (choix != 4);
    }
    
    /**
     * Utilitaire pour tronquer les textes trop longs
     */
    private String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}