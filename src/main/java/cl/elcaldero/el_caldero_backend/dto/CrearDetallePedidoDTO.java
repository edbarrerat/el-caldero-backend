package cl.elcaldero.el_caldero_backend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CrearDetallePedidoDTO {

    @NotNull
    @Min(1)
    private Integer idProducto;

    @NotNull
    @Min(1)
    private Integer cantidad;
}