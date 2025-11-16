package ism.mae.repository.impl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ism.mae.entity.Categorie;
import ism.mae.repository.CategorieRepository;

public class CategorieRepositoryImpl implements CategorieRepository {
   
    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/mae_2026_gescom_java",
            "root",
            ""
        );
    }
   
    @Override
    public boolean insertCategorie(Categorie categorie) {
        int result = 0;
        try {
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO `categories` (`id`, `name`) VALUES (NULL, ?)"
            );
            ps.setString(1, categorie.getName());
            result = ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result != 0;
    }

    @Override
    public Optional<Categorie> findCategorieByName(String name) {
        try {
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM `categories` WHERE `name` like ?"
            );
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
           
            Categorie categorie = null;
            if (rs.next()) {
                categorie = Categorie.builder()
                    .id(rs.getInt("id"))
                    .name(rs.getString("name"))
                    .build();
            }
            return categorie == null ? Optional.empty() : Optional.of(categorie);
        } catch (Exception e) {
            System.out.println("Erreur de chargement du Driver");
            e.printStackTrace();
        }
        return Optional.empty();
    }
   
    @Override
    public List<Categorie> findAllCategories() {
        List<Categorie> categories = new ArrayList<>();
        try {
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM `categories`");
            ResultSet rs = ps.executeQuery();
           
            while (rs.next()) {
                categories.add(
                    Categorie.builder()
                        .id(rs.getInt("id"))
                        .name(rs.getString("name"))
                        .build()
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return categories;
    }
}