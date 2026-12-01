package cl.elcaldero.el_caldero_backend.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class DetallePedidoRespuestaDTO {

    private Integer idDetalle;

    private Integer idProducto;

    private String nombreProducto;

    private Integer cantidad;

    private BigDecimal precioUnitario;
}