package ism.mae.repository;

import java.util.List;
import java.util.Optional;
import ism.mae.entity.Produit;

public interface ProduitRepository {
    boolean insertProduit(Produit produit);
    List<Produit> findAllProduits();
    List<Produit> findProduitsByCategorieId(int categorieId);
    Optional<Produit> findProduitById(int id);
    boolean updateStock(int produitId, double nouvelleQuantite);
}