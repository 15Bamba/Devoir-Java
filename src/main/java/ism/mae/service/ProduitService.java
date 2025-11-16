package ism.mae.service;

import java.util.List;
import java.util.Optional;
import ism.mae.entity.Produit;

public interface ProduitService {
    boolean addProduit(Produit produit);
    List<Produit> getAllProduits();
    List<Produit> getProduitsByCategorie(int categorieId);
    Optional<Produit> getProduitById(int id);
    boolean updateStock(int produitId, double nouvelleQuantite);
}