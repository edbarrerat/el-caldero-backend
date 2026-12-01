package cl.elcaldero.el_caldero_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ImagenesDTO {

    private Integer idImagen;

    @NotBlank(message = "La URL de la imagen es obligatoria")
    @Size(max = 1000, message = "La URL de la imagen no puede superar los 1000 caracteres")
    private String url;

    @NotNull(message = "El campo principal es obligatorio")
    private Boolean principal;

    @NotNull(message = "El ID del producto es obligatorio")
    private Integer idProducto;
}