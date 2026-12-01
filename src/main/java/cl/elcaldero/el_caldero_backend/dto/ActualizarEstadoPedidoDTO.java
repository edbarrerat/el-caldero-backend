package cl.elcaldero.el_caldero_backend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ActualizarEstadoPedidoDTO {

    @NotNull
    @Min(1)
    private Integer idEstado;
}