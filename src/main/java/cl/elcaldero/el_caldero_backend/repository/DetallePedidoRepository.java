package cl.elcaldero.el_caldero_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.elcaldero.el_caldero_backend.model.DetallePedido;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Integer> {

    List<DetallePedido> findByIdPedido(Integer idPedido);
}