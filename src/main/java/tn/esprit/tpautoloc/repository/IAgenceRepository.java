package tn.esprit.tpautoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.tpautoloc.domain.Agence;

import java.util.List;
import java.util.Optional;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // Signatures demandées par le sujet
    Optional<Agence> findByVille(String ville);

    Optional<Agence> findByNomContaining(String nom);

    // Variantes List : sûres si plusieurs agences partagent la ville / un bout de nom
    // (un Optional lèverait IncorrectResultSizeDataAccessException). Utilisées par le service.
    List<Agence> findAllByVille(String ville);

    List<Agence> findAllByNomContaining(String nom);
}
