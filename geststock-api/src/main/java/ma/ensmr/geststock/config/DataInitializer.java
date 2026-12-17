package ma.ensmr.geststock.config;

import ma.ensmr.geststock.entity.Categorie;
import ma.ensmr.geststock.entity.Produit;
import ma.ensmr.geststock.repository.CategorieRepository;
import ma.ensmr.geststock.repository.ProduitRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Insère un jeu de données de démonstration au premier démarrage (base vide).
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategorieRepository categorieRepository;
    private final ProduitRepository produitRepository;

    public DataInitializer(CategorieRepository categorieRepository, ProduitRepository produitRepository) {
        this.categorieRepository = categorieRepository;
        this.produitRepository = produitRepository;
    }

    @Override
    public void run(String... args) {
        if (categorieRepository.count() > 0) {
            return; // la base contient déjà des données
        }
        Categorie informatique = categorieRepository.save(
                new Categorie("Informatique", "Matériel et accessoires informatiques"));
        Categorie papeterie = categorieRepository.save(
                new Categorie("Papeterie", "Fournitures de bureau"));
        Categorie mobilier = categorieRepository.save(
                new Categorie("Mobilier", "Mobilier de bureau"));

        produitRepository.saveAll(List.of(
                produit("INF-001", "Clavier mécanique", "Clavier AZERTY rétroéclairé", "25.00", 40,
                        informatique),
                produit("INF-002", "Souris sans fil", "Souris optique 2,4 GHz", "15.50", 3, informatique),
                produit("INF-003", "Écran 24 pouces", "Dalle IPS Full HD", "1250.00", 12, informatique),
                produit("PAP-001", "Cahier A4", "Cahier 96 pages grands carreaux", "2.90", 120, papeterie),
                produit("PAP-002", "Stylos bleus (boîte de 50)", null, "45.00", 25, papeterie),
                produit("PAP-003", "Agrafeuse de bureau", "Capacité 25 feuilles", "18.00", 2, papeterie),
                produit("MOB-001", "Bureau 140 cm", "Plateau mélaminé blanc", "890.00", 5, mobilier),
                produit("MOB-002", "Chaise ergonomique", "Dossier maillé réglable", "650.00", 8,
                        mobilier)));
        log.info("Jeu de données de démonstration inséré : 3 catégories, 8 produits");
    }

    private Produit produit(String reference, String nom, String description, String prix,
                            int quantite, Categorie categorie) {
        Produit produit = new Produit();
        produit.setReference(reference);
        produit.setNom(nom);
        produit.setDescription(description);
        produit.setPrix(new BigDecimal(prix));
        produit.setQuantite(quantite);
        produit.setCategorie(categorie);
        return produit;
    }
}
