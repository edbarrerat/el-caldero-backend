package cl.elcaldero.el_caldero_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import cl.elcaldero.el_caldero_backend.model.Producto;
import jakarta.persistence.LockModeType;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Producto findByIdProducto(Integer idProducto);
}