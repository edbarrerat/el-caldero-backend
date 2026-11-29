package cl.elcaldero.el_caldero_backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import cl.elcaldero.el_caldero_backend.model.Expansion;

@Repository
public interface ExpansionRepository extends JpaRepository<Expansion, Integer> {
    List<Expansion> findByIdJuego(Integer idJuego);
}