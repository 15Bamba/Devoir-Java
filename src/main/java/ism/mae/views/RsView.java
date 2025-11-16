package ism.mae.views;

import java.util.List;
import java.util.Scanner;
import ism.mae.entity.Categorie;
import ism.mae.entity.Produit;
import ism.mae.service.CategorieService;
import ism.mae.service.ProduitService;

public class RsView {
    private CategorieService categorieService;
    private ProduitService produitService;
    private Scanner scanner = new Scanner(System.in);
    
    public RsView(CategorieService categorieService, ProduitService produitService) {
        this.categorieService = categorieService;
        this.produitService = produitService;
    }
    
    public Categorie saisieCategorie() {
        String libelle;
        do {
            System.out.println("Entrer le nom de la catégorie");
            libelle = scanner.nextLine();
        } while (libelle.equals(""));
        
        return Categorie.builder()
            .name(libelle)
            .build();
    }
    
    public Produit saisieProduit() {
        String name;
        double qteStock, pu;
        
        do {
            System.out.println("Entrer le nom du produit");
            name = scanner.nextLine();
        } while (name.equals(""));
        
        System.out.println("Entrer la quantité en stock");
        qteStock = scanner.nextDouble();
        
        System.out.println("Entrer le prix unitaire");
        pu = scanner.nextDouble();
        scanner.nextLine(); // Consommer le retour à la ligne
        
        // Choisir une catégorie
        List<Categorie> categories = categorieService.getAllCategories();
        if (categories.isEmpty()) {
            System.out.println("Aucune catégorie disponible. Veuillez d'abord créer une catégorie.");
            return null;
        }
        
        System.out.println("Choisissez une catégorie :");
        for (int i = 0; i < categories.size(); i++) {
            System.out.println((i + 1) + " - " + categories.get(i).getName());
        }
        
        int choixCategorie = scanner.nextInt();
        scanner.nextLine(); // Consommer le retour à la ligne
        
        if (choixCategorie < 1 || choixCategorie > categories.size()) {
            System.out.println("Choix invalide");
            return null;
        }
        
        Categorie categorieChoisie = categories.get(choixCategorie - 1);
        
        return Produit.builder()
            .name(name)
            .qteStock(qteStock)
            .pu(pu)
            .categorie(categorieChoisie)
            .build();
    }
    
    public void afficheCategories(List<Categorie> categories) {
        if (categories.isEmpty()) {
            System.out.println("Aucune catégorie trouvée");
            return;
        }
        System.out.println("\n=== Liste des Catégories ===");
        for (Categorie categorie : categories) {
            System.out.println(categorie);
        }
        System.out.println();
    }
    
    public void afficheProduits(List<Produit> produits) {
        if (produits.isEmpty()) {
            System.out.println("Aucun produit trouvé");
            return;
        }
        System.out.println("\n=== Liste des Produits ===");
        for (Produit produit : produits) {
            System.out.printf("ID: %d | Nom: %s | Stock: %.2f | Prix: %.2f FCFA | Catégorie: %s\n",
                produit.getId(),
                produit.getName(),
                produit.getQteStock(),
                produit.getPu(),
                produit.getCategorie().getName()
            );
        }
        System.out.println();
    }
    
    public int menu() {
        System.out.println("\n=== Menu Responsable Stock ===");
        System.out.println("1 - Ajouter Catégorie");
        System.out.println("2 - Lister toutes les Catégories");
        System.out.println("3 - Ajouter des Produits");
        System.out.println("4 - Lister les Produits");
        System.out.println("5 - Filtrer les Produits par Catégorie");
        System.out.println("6 - Quitter");
        System.out.print("Faites votre choix : ");
        return scanner.nextInt();
    }
    
    public void main() {
        int choix;
        do {
            choix = menu();
            scanner.nextLine(); // Consommer le retour à la ligne
            
            switch (choix) {
                case 1:
                    Categorie categorie = saisieCategorie();
                    if (categorieService.getCategorieByName(categorie.getName()).isPresent()) {
                        System.out.println("Cette catégorie existe déjà");
                    } else {
                        if (categorieService.addCategorie(categorie)) {
                            System.out.println("Catégorie ajoutée avec succès");
                        } else {
                            System.out.println("Erreur lors de l'ajout de la catégorie");
                        }
                    }
                    break;
                    
                case 2:
                    List<Categorie> categories = categorieService.getAllCategories();
                    afficheCategories(categories);
                    break;
                    
                case 3:
                    Produit produit = saisieProduit();
                    if (produit != null) {
                        if (produitService.addProduit(produit)) {
                            System.out.println("Produit ajouté avec succès");
                        } else {
                            System.out.println("Erreur lors de l'ajout du produit");
                        }
                    }
                    break;
                    
                case 4:
                    List<Produit> produits = produitService.getAllProduits();
                    afficheProduits(produits);
                    break;
                    
                case 5:
                    List<Categorie> cats = categorieService.getAllCategories();
                    if (cats.isEmpty()) {
                        System.out.println("Aucune catégorie disponible");
                        break;
                    }
                    
                    System.out.println("Choisissez une catégorie :");
                    for (int i = 0; i < cats.size(); i++) {
                        System.out.println((i + 1) + " - " + cats.get(i).getName());
                    }
                    
                    int choixCat = scanner.nextInt();
                    scanner.nextLine();
                    
                    if (choixCat >= 1 && choixCat <= cats.size()) {
                        Categorie cat = cats.get(choixCat - 1);
                        List<Produit> produitsFiltre = produitService.getProduitsByCategorie(cat.getId());
                        afficheProduits(produitsFiltre);
                    } else {
                        System.out.println("Choix invalide");
                    }
                    break;
                    
                case 6:
                    System.out.println("Déconnexion...");
                    break;
                    
                default:
                    System.out.println("Choix invalide");
                    break;
            }
        } while (choix != 6);
    }
}