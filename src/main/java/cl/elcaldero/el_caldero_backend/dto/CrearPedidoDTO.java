package cl.elcaldero.el_caldero_backend.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CrearPedidoDTO {

    @NotNull
    @Min(1)
    private Integer idMetodoPago;

    @NotNull
    @Min(1)
    private Integer idMetodoEnvio;

    @Min(1)
    private Integer idDireccionEnvio;

    @NotEmpty
    @Valid
    private List<@NotNull CrearDetallePedidoDTO> detalles;
}