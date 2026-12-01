package cl.elcaldero.el_caldero_backend.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import lombok.Data;

@Data
public class PedidoRespuestaDTO {

    private Integer idPedido;

    private OffsetDateTime fecha;

    private BigDecimal total;

    private Integer idUsuario;

    private String nombreCliente;

    private Integer idEstado;

    private String nombreEstado;

    private Integer idMetodoPago;

    private Integer idMetodoEnvio;

    private Integer idDireccionEnvio;

    private List<DetallePedidoRespuestaDTO> detalles;
}