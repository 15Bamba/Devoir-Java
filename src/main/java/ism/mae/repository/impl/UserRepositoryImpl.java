package ism.mae.repository.impl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;
import ism.mae.entity.RoleEnum;
import ism.mae.entity.User;
import ism.mae.repository.UserRepository;

public class UserRepositoryImpl implements UserRepository {
   
    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/mae_2026_gescom_java",
            "root",
            ""
        );
    }
   
    @Override
    public Optional<User> findUserByLoginAndPassword(String login, String password) {
        try {
            System.out.println("DEBUG : Tentative de connexion avec login=" + login);
            Connection conn = getConnection();
            System.out.println("DEBUG : Connexion à la BD réussie");
           
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id, name, role FROM `users` WHERE `login` like ? and password like ?"
            );
            ps.setString(1, login);
            ps.setString(2, password);
           
            System.out.println("DEBUG : Exécution de la requête SQL");
            ResultSet rs = ps.executeQuery();
           
            User user = null;
            if (rs.next()) {
                System.out.println("DEBUG : Utilisateur trouvé - ID=" + rs.getInt("id"));
                RoleEnum role = rs.getString("role").equals("RS") ?
                    RoleEnum.RESPONSABLE_STOCK : RoleEnum.BOUTIQUIER;
                   
                user = User.builder()
                    .id(rs.getInt("id"))
                    .name(rs.getString("name"))
                    .role(role)
                    .build();
                   
                System.out.println("DEBUG : User créé - " + user.getName() + " / Role=" + user.getRole());
            } else {
                System.out.println("DEBUG : Aucun utilisateur trouvé avec ces identifiants");
            }
            return user == null ? Optional.empty() : Optional.of(user);
        } catch (Exception e) {
            System.out.println("ERREUR : Problème lors de la connexion");
            e.printStackTrace();
        }
        return Optional.empty();
    }
}