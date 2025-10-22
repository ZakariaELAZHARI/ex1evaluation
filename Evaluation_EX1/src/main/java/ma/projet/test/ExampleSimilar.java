package ma.projet.test;

import ma.projet.classes.Categorie;
import ma.projet.classes.Produit;
import ma.projet.classes.Commande;
import ma.projet.classes.LigneCommandeProduit;
import ma.projet.service.ProduitService;
import ma.projet.service.CommandeService;
import ma.projet.service.LigneCommandeService;
import ma.projet.util.HibernateConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;
import java.util.List;

public class ExampleSimilar {

    public static void main(String[] args) {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(HibernateConfig.class);

        ProduitService produitService = context.getBean(ProduitService.class);
        CommandeService commandeService = context.getBean(CommandeService.class);
        LigneCommandeService ligneService = context.getBean(LigneCommandeService.class);

        // Création de catégories
        Categorie catFood = new Categorie();
        catFood.setCode("F1");
        catFood.setLibelle("Alimentation");

        Categorie catElectro = new Categorie();
        catElectro.setCode("E1");
        catElectro.setLibelle("Electroménager");

        // Création de produits
        Produit prodA = new Produit();
        prodA.setReference("FOOD-01");
        prodA.setPrix(25.5f);
        prodA.setCategorie(catFood);

        Produit prodB = new Produit();
        prodB.setReference("ELEC-07");
        prodB.setPrix(599.99f);
        prodB.setCategorie(catElectro);

        // Persistance
        produitService.create(prodA);
        produitService.create(prodB);

        // Afficher tous les produits (findAll)
        System.out.println("\n--- Tous les produits (après création) ---");
        List<Produit> all = produitService.findAll();
        for (Produit p : all) {
            System.out.printf("ID:%-3d Réf:%-10s Prix:%.2f Catégorie:%s%n",
                    p.getId(), p.getReference(), p.getPrix(), p.getCategorie() != null ? p.getCategorie().getLibelle() : "N/A");
        }

        // Mettre à jour le prix de prodA
        prodA.setPrix(28.0f);
        produitService.update(prodA);

        System.out.println("\n--- Produit après mise à jour ---");
        Produit fetched = produitService.findById(prodA.getId());
        System.out.printf("ID:%d Réf:%s Prix:%.2f\n", fetched.getId(), fetched.getReference(), fetched.getPrix());

        // Créer une commande et une ligne de commande
        Commande commande = new Commande();
        commande.setDate(LocalDate.now());
        commandeService.create(commande);

        LigneCommandeProduit ligne = new LigneCommandeProduit();
        ligne.setProduit(prodB);
        ligne.setCommande(commande);
        ligne.setQuantite(2);
        ligneService.create(ligne);

        // Afficher les produits par catégorie 'Alimentation'
        System.out.println("\n--- Produits par catégorie Alimentation ---");
        List<Produit> foodProducts = produitService.findByCategorie(catFood);
        for (Produit p : foodProducts) {
            System.out.printf("Réf:%-10s Prix:%.2f\n", p.getReference(), p.getPrix());
        }

        // Afficher produits d'une commande
        System.out.println("\n--- Produits pour la commande créée ---");
        produitService.findByCommande(commande.getId());

        // Suppression d'un produit (exemple)
        produitService.delete(prodA);
        System.out.println("\n--- Tous les produits (après suppression de prodA) ---");
        all = produitService.findAll();
        for (Produit p : all) {
            System.out.printf("ID:%-3d Réf:%-10s Prix:%.2f\n", p.getId(), p.getReference(), p.getPrix());
        }

        context.close();
    }
}
