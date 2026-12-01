package cl.elcaldero.el_caldero_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import cl.elcaldero.el_caldero_backend.model.Marca;


public interface MarcaRepository extends JpaRepository<Marca, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
}