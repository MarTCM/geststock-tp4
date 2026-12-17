package ma.ensmr.geststock.repository;

import ma.ensmr.geststock.entity.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    /** Vrai si une catégorie porte déjà ce nom (sans tenir compte de la casse). */
    boolean existsByNomIgnoreCase(String nom);

    /** Même test, en ignorant la catégorie en cours de modification. */
    boolean existsByNomIgnoreCaseAndIdNot(String nom, Long id);
}
