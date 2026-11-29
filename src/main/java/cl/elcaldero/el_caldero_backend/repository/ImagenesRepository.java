package cl.elcaldero.el_caldero_backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import cl.elcaldero.el_caldero_backend.model.Imagenes;

@Repository
public interface ImagenesRepository extends JpaRepository<Imagenes, Integer> {
    List<Imagenes> findByIdProducto(Integer idProducto);
}