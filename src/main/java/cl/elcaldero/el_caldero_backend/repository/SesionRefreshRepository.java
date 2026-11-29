package cl.elcaldero.el_caldero_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;

import cl.elcaldero.el_caldero_backend.model.SesionRefresh;

public interface SesionRefreshRepository extends JpaRepository<SesionRefresh, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    SesionRefresh findByTokenHash(String tokenHash);
}