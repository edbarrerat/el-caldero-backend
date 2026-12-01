package cl.elcaldero.el_caldero_backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ActualizarRolUsuarioDTO {

    @NotNull(message = "El rol del usuario es obligatorio")
    @Min(1)
    private Integer idRol;
}