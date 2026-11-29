package cl.elcaldero.el_caldero_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import cl.elcaldero.el_caldero_backend.model.Region;

@Repository
public interface RegionRepository extends JpaRepository<Region, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
}