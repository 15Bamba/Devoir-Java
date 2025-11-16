package ism.mae.service.impl;

import java.util.List;
import java.util.Optional;
import ism.mae.entity.Produit;
import ism.mae.repository.ProduitRepository;
import ism.mae.service.ProduitService;

public class ProduitServiceImpl implements ProduitService {
    
    // Couplage Faible ==> OCP
    private ProduitRepository produitRepository;
    
    // Dependency Injection
    public ProduitServiceImpl(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @Override
    public boolean addProduit(Produit produit) {
        return produitRepository.insertProduit(produit);
    }

    @Override
    public List<Produit> getAllProduits() {
        return produitRepository.findAllProduits();
    }

    @Override
    public List<Produit> getProduitsByCategorie(int categorieId) {
        return produitRepository.findProduitsByCategorieId(categorieId);
    }

    @Override
    public Optional<Produit> getProduitById(int id) {
        return produitRepository.findProduitById(id);
    }

    @Override
    public boolean updateStock(int produitId, double nouvelleQuantite) {
        return produitRepository.updateStock(produitId, nouvelleQuantite);
    }
}