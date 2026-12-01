package cl.elcaldero.el_caldero_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.elcaldero.el_caldero_backend.model.Direccion;

public interface DireccionRepository
        extends JpaRepository<Direccion, Integer> {

    List<Direccion> findByIdComuna(Integer idComuna);

    List<Direccion> findByActivoTrue();

    List<Direccion> findByIdUsuarioAndActivoTrue(Integer idUsuario);

    List<Direccion> findByIdComunaAndActivoTrue(Integer idComuna);

    @Query("SELECT d.idUsuario FROM Direccion d WHERE d.idDireccion = :id")
    Integer buscarIdUsuarioPorDireccion(@Param("id") Integer id);
}