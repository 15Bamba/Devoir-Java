package ism.mae.repository.impl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ism.mae.entity.Categorie;
import ism.mae.entity.Commande;
import ism.mae.entity.DetailCommande;
import ism.mae.entity.Produit;
import ism.mae.entity.RoleEnum;
import ism.mae.entity.User;
import ism.mae.repository.CommandeRepository;

public class CommandeRepositoryImpl implements CommandeRepository {
   
    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/mae_2026_gescom_java",
            "root",
            ""
        );
    }

    @Override
    public int insertCommande(Commande commande) {
        int generatedId = 0;
        try {
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO `commandes` (`id`, `dateCommande`, `montantTotal`, `boutiquier_id`) VALUES (NULL, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            ps.setTimestamp(1, Timestamp.valueOf(commande.getDateCommande()));
            ps.setDouble(2, commande.getMontantTotal());
            ps.setInt(3, commande.getBoutiquier().getId());
           
            ps.executeUpdate();
           
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                generatedId = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return generatedId;
    }

    @Override
    public boolean insertDetailCommande(DetailCommande detail) {
        int result = 0;
        try {
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO `detail_commandes` (`id`, `quantite`, `prixUnitaire`, `produit_id`, `commande_id`) VALUES (NULL, ?, ?, ?, ?)"
            );
            ps.setDouble(1, detail.getQuantite());
            ps.setDouble(2, detail.getPrixUnitaire());
            ps.setInt(3, detail.getProduit().getId());
            ps.setInt(4, detail.getCommande().getId());
            result = ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result != 0;
    }

    @Override
    public List<Commande> findAllCommandes() {
        List<Commande> commandes = new ArrayList<>();
        try {
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT c.*, u.id as user_id, u.name as user_name, u.role FROM `commandes` c " +
                "INNER JOIN `users` u ON c.boutiquier_id = u.id ORDER BY c.dateCommande DESC"
            );
            ResultSet rs = ps.executeQuery();
           
            while (rs.next()) {
                RoleEnum role = rs.getString("role").equals("RS") ?
                    RoleEnum.RESPONSABLE_STOCK : RoleEnum.BOUTIQUIER;
                   
                User boutiquier = User.builder()
                    .id(rs.getInt("user_id"))
                    .name(rs.getString("user_name"))
                    .role(role)
                    .build();
                   
                commandes.add(Commande.builder()
                    .id(rs.getInt("id"))
                    .dateCommande(rs.getTimestamp("dateCommande").toLocalDateTime())
                    .montantTotal(rs.getDouble("montantTotal"))
                    .boutiquier(boutiquier)
                    .build()
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return commandes;
    }

    @Override
    public Optional<Commande> findCommandeById(int id) {
        try {
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT c.*, u.id as user_id, u.name as user_name, u.role FROM `commandes` c " +
                "INNER JOIN `users` u ON c.boutiquier_id = u.id WHERE c.id = ?"
            );
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
           
            if (rs.next()) {
                RoleEnum role = rs.getString("role").equals("RS") ?
                    RoleEnum.RESPONSABLE_STOCK : RoleEnum.BOUTIQUIER;
                   
                User boutiquier = User.builder()
                    .id(rs.getInt("user_id"))
                    .name(rs.getString("user_name"))
                    .role(role)
                    .build();
                   
                Commande commande = Commande.builder()
                    .id(rs.getInt("id"))
                    .dateCommande(rs.getTimestamp("dateCommande").toLocalDateTime())
                    .montantTotal(rs.getDouble("montantTotal"))
                    .boutiquier(boutiquier)
                    .build();
                   
                return Optional.of(commande);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<DetailCommande> findDetailsByCommandeId(int commandeId) {
        List<DetailCommande> details = new ArrayList<>();
        try {
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT d.*, p.id as prod_id, p.name as prod_name, p.pu, " +
                "c.id as cat_id, c.name as cat_name " +
                "FROM `detail_commandes` d " +
                "INNER JOIN `produits` p ON d.produit_id = p.id " +
                "INNER JOIN `categories` c ON p.categorie_id = c.id " +
                "WHERE d.commande_id = ?"
            );
            ps.setInt(1, commandeId);
            ResultSet rs = ps.executeQuery();
           
            while (rs.next()) {
                Categorie categorie = Categorie.builder()
                    .id(rs.getInt("cat_id"))
                    .name(rs.getString("cat_name"))
                    .build();
                   
                Produit produit = Produit.builder()
                    .id(rs.getInt("prod_id"))
                    .name(rs.getString("prod_name"))
                    .pu(rs.getDouble("pu"))
                    .categorie(categorie)
                    .build();
                   
                details.add(DetailCommande.builder()
                    .id(rs.getInt("id"))
                    .quantite(rs.getDouble("quantite"))
                    .prixUnitaire(rs.getDouble("prixUnitaire"))
                    .produit(produit)
                    .build()
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return details;
    }
}