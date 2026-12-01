package cl.elcaldero.el_caldero_backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import cl.elcaldero.el_caldero_backend.model.Comuna;

public interface ComunaRepository extends JpaRepository<Comuna, Integer> {
    List<Comuna> findByIdRegion(Integer idRegion);
}