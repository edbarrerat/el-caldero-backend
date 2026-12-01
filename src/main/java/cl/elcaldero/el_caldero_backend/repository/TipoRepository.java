package cl.elcaldero.el_caldero_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import cl.elcaldero.el_caldero_backend.model.Tipo;


public interface TipoRepository extends JpaRepository<Tipo, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
}