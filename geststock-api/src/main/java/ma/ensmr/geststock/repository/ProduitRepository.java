package ma.ensmr.geststock.repository;

import ma.ensmr.geststock.entity.Produit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    // ----- Contrôles d'unicité -----
    boolean existsByReferenceIgnoreCase(String reference);

    boolean existsByReferenceIgnoreCaseAndIdNot(String reference, Long id);

    /** Utilisé avant de supprimer une catégorie. */
    boolean existsByCategorieId(Long categorieId);

    // ----- Recherches dérivées du nom de la méthode -----
    // @EntityGraph charge la catégorie dans la même requête SQL (évite le problème « N+1 »)
    @EntityGraph(attributePaths = "categorie")
    List<Produit> findByNomContainingIgnoreCaseOrderByNomAsc(String nom);

    @EntityGraph(attributePaths = "categorie")
    List<Produit> findByNomContainingIgnoreCaseAndCategorieIdOrderByNomAsc(String nom, Long categorieId);

    // ----- Requête personnalisée (JPQL) -----
    @Query("select p from Produit p join fetch p.categorie "
            + "where p.quantite <= :seuil order by p.quantite asc, p.nom asc")
    List<Produit> findStockFaible(@Param("seuil") int seuil);
}
