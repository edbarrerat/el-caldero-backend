package cl.elcaldero.el_caldero_backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import cl.elcaldero.el_caldero_backend.model.Direccion;

@Repository
public interface DireccionRepository extends JpaRepository<Direccion, Integer> {
    List<Direccion> findByIdComuna(Integer idComuna);
    List<Direccion> findByActivoTrue();
    List<Direccion> findByIdUsuarioAndActivoTrue(Integer idUsuario);
    List<Direccion> findByIdComunaAndActivoTrue(Integer idComuna);
}