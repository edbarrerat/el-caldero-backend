package cl.elcaldero.el_caldero_backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import cl.elcaldero.el_caldero_backend.model.Imagenes;


public interface ImagenesRepository extends JpaRepository<Imagenes, Integer> {
    List<Imagenes> findByIdProducto(Integer idProducto);
}