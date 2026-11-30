package cl.elcaldero.el_caldero_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;

import cl.elcaldero.el_caldero_backend.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    boolean existsByEmailIgnoreCase(String email);

    Usuario findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdUsuarioNot(String email, Integer idUsuario);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Usuario findByIdUsuario(Integer idUsuario);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Usuario findUsuarioByEmailIgnoreCase(String email);
}