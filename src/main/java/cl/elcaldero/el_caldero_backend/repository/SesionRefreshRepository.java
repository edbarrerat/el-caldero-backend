package cl.elcaldero.el_caldero_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import cl.elcaldero.el_caldero_backend.model.SesionRefresh;

public interface SesionRefreshRepository extends JpaRepository<SesionRefresh, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    SesionRefresh findByTokenHash(String tokenHash);

    @Modifying
    @Query("UPDATE SesionRefresh s SET s.revocado = true WHERE s.idUsuario = :idUsuario AND s.revocado = false")
    void revocarSesionesPorUsuario(@Param("idUsuario") Integer idUsuario);

    @Query("SELECT s.idUsuario FROM SesionRefresh s WHERE s.tokenHash = :tokenHash")
    Integer buscarIdUsuarioPorTokenHash(@Param("tokenHash") String tokenHash);
}