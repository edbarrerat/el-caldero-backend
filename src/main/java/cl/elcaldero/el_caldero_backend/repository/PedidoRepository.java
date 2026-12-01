package cl.elcaldero.el_caldero_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import cl.elcaldero.el_caldero_backend.model.Pedido;
import jakarta.persistence.LockModeType;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findByIdUsuarioOrderByFechaDesc(Integer idUsuario);

    List<Pedido> findAllByOrderByFechaDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Pedido findByIdPedido(Integer idPedido);
    boolean existsByIdDireccionEnvio(Integer idDireccionEnvio);
}