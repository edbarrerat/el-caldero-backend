package cl.elcaldero.el_caldero_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import cl.elcaldero.el_caldero_backend.model.Juego;

@Repository
public interface JuegoRepository extends JpaRepository<Juego, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
}