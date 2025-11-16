package ism.mae.entity;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class Produit {
      private int id;
      private String name;
      private double qteStock;
      private double pu;
       private  Categorie categorie;

}


