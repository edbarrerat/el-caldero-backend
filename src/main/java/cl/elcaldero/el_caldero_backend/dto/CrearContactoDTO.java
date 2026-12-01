package cl.elcaldero.el_caldero_backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CrearContactoDTO {

    @NotBlank(message = "El telefono es obligatorio")
    @Size(max = 20, message = "El telefono no puede superar los 20 caracteres")
    private String telefono;

    @Min(value = 1, message = "El identificador del usuario debe ser mayor a cero")
    private Integer idUsuario;
}