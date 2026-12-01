package cl.elcaldero.el_caldero_backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ActualizarEstadoUsuarioDTO {

    @NotNull(message = "El estado del usuario es obligatorio")
    private Boolean activo;
}