package ism.mae;

import ism.mae.entity.RoleEnum;
import ism.mae.entity.User;
import ism.mae.repository.UserRepository;
import ism.mae.repository.impl.CategorieRepositoryImpl;
import ism.mae.repository.impl.CommandeRepositoryImpl;
import ism.mae.repository.impl.ProduitRepositoryImpl;
import ism.mae.repository.impl.UserRepositoryImpl;
import ism.mae.service.impl.CategorieServiceImpl;
import ism.mae.service.impl.CommandeServiceImpl;
import ism.mae.service.impl.ProduitServiceImpl;
import ism.mae.service.impl.UserServiceImpl;
import ism.mae.views.AuthView;
import ism.mae.views.BoutiquierView;
import ism.mae.views.RsView;

public class Main {
    public static void main(String[] args) {
        
        
        UserRepository userRepository = new UserRepositoryImpl();
        CategorieRepositoryImpl categorieRepository = new CategorieRepositoryImpl();
        ProduitRepositoryImpl produitRepository = new ProduitRepositoryImpl();
        CommandeRepositoryImpl commandeRepository = new CommandeRepositoryImpl();
        
       
        UserServiceImpl userService = new UserServiceImpl(userRepository);
        CategorieServiceImpl categorieService = new CategorieServiceImpl(categorieRepository);
        ProduitServiceImpl produitService = new ProduitServiceImpl(produitRepository);
        CommandeServiceImpl commandeService = new CommandeServiceImpl(commandeRepository, produitRepository);
        
       
        AuthView authView = new AuthView(userService);
        User user = authView.connexion();
        
        
        System.out.println("\n==============================================");
        System.out.println("Bienvenue " + user.getName());
        System.out.println("Rôle : " + (user.getRole() == RoleEnum.RESPONSABLE_STOCK ? 
            "Responsable Stock" : "Boutiquier"));
        System.out.println("==============================================\n");
        
       
        RoleEnum roleUserConnect = user.getRole();
        
        switch (roleUserConnect) {
            case RESPONSABLE_STOCK:

                RsView rsView = new RsView(categorieService, produitService);
                rsView.main();
                break;
                
            case BOUTIQUIER:
                
                BoutiquierView boutiquierView = new BoutiquierView(commandeService, produitService, user);
                boutiquierView.main();
                break;
                
            default:
                System.out.println("Rôle non reconnu");
                break;
        }
     
        System.out.println("\n==============================================");
        System.out.println("Au revoir " + user.getName() + " !");
        System.out.println("==============================================");
    }
}