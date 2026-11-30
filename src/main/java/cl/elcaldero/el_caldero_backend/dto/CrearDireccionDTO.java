package cl.elcaldero.el_caldero_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CrearDireccionDTO {

    @NotBlank(message = "La calle es obligatoria")
    @Size(max = 150, message = "La calle no puede superar los 150 caracteres")
    private String calle;

    @NotBlank(message = "El número es obligatorio")
    @Size(max = 20, message = "El número no puede superar los 20 caracteres")
    private String numero;

    @Size(max = 50, message = "El departamento no puede superar los 50 caracteres")
    private String departamento;

    @Size(max = 255, message = "La referencia no puede superar los 255 caracteres")
    private String referencia;

    @NotNull(message = "La comuna es obligatoria")
    private Integer idComuna;

    private Integer idUsuario;
}