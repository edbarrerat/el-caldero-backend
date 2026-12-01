package cl.elcaldero.el_caldero_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.elcaldero.el_caldero_backend.model.Contacto;

public interface ContactoRepository extends JpaRepository<Contacto, Integer> {

    List<Contacto> findByIdUsuario(Integer idUsuario);

    boolean existsByIdUsuarioAndTelefono(Integer idUsuario, String telefono);

    boolean existsByIdUsuarioAndTelefonoAndIdContactoNot(
        Integer idUsuario, String telefono, Integer idContacto
    );

    @Query("SELECT c.idUsuario FROM Contacto c WHERE c.idContacto = :idContacto")
    Integer buscarIdUsuarioPorContacto(@Param("idContacto") Integer idContacto);
}