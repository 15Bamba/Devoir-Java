package ism.mae.repository.impl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ism.mae.entity.Categorie;
import ism.mae.entity.Produit;
import ism.mae.repository.ProduitRepository;

public class ProduitRepositoryImpl implements ProduitRepository {
   
    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/mae_2026_gescom_java",
            "root",
            ""
        );
    }

    @Override
    public boolean insertProduit(Produit produit) {
        int result = 0;
        try {
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO `produits` (`id`, `name`, `qteStock`, `pu`, `categorie_id`) VALUES (NULL, ?, ?, ?, ?)"
            );
            ps.setString(1, produit.getName());
            ps.setDouble(2, produit.getQteStock());
            ps.setDouble(3, produit.getPu());
            ps.setInt(4, produit.getCategorie().getId());
            result = ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result != 0;
    }

    @Override
    public List<Produit> findAllProduits() {
        List<Produit> produits = new ArrayList<>();
        try {
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT p.*, c.id as cat_id, c.name as cat_name FROM `produits` p " +
                "INNER JOIN `categories` c ON p.categorie_id = c.id"
            );
            ResultSet rs = ps.executeQuery();
           
            while (rs.next()) {
                Categorie categorie = Categorie.builder()
                    .id(rs.getInt("cat_id"))
                    .name(rs.getString("cat_name"))
                    .build();
                   
                produits.add(Produit.builder()
                    .id(rs.getInt("id"))
                    .name(rs.getString("name"))
                    .qteStock(rs.getDouble("qteStock"))
                    .pu(rs.getDouble("pu"))
                    .categorie(categorie)
                    .build()
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return produits;
    }

    @Override
    public List<Produit> findProduitsByCategorieId(int categorieId) {
        List<Produit> produits = new ArrayList<>();
        try {
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT p.*, c.id as cat_id, c.name as cat_name FROM `produits` p " +
                "INNER JOIN `categories` c ON p.categorie_id = c.id WHERE c.id = ?"
            );
            ps.setInt(1, categorieId);
            ResultSet rs = ps.executeQuery();
           
            while (rs.next()) {
                Categorie categorie = Categorie.builder()
                    .id(rs.getInt("cat_id"))
                    .name(rs.getString("cat_name"))
                    .build();
                   
                produits.add(Produit.builder()
                    .id(rs.getInt("id"))
                    .name(rs.getString("name"))
                    .qteStock(rs.getDouble("qteStock"))
                    .pu(rs.getDouble("pu"))
                    .categorie(categorie)
                    .build()
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return produits;
    }

    @Override
    public Optional<Produit> findProduitById(int id) {
        try {
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT p.*, c.id as cat_id, c.name as cat_name FROM `produits` p " +
                "INNER JOIN `categories` c ON p.categorie_id = c.id WHERE p.id = ?"
            );
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
           
            if (rs.next()) {
                Categorie categorie = Categorie.builder()
                    .id(rs.getInt("cat_id"))
                    .name(rs.getString("cat_name"))
                    .build();
                   
                Produit produit = Produit.builder()
                    .id(rs.getInt("id"))
                    .name(rs.getString("name"))
                    .qteStock(rs.getDouble("qteStock"))
                    .pu(rs.getDouble("pu"))
                    .categorie(categorie)
                    .build();
                   
                return Optional.of(produit);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public boolean updateStock(int produitId, double nouvelleQuantite) {
        int result = 0;
        try {
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE `produits` SET `qteStock` = ? WHERE `id` = ?"
            );
            ps.setDouble(1, nouvelleQuantite);
            ps.setInt(2, produitId);
            result = ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result != 0;
    }
}