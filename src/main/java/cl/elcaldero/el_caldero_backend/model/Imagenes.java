package cl.elcaldero.el_caldero_backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
@Entity 
@Table (name = "imagenes")
public class Imagenes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_imagen")
    private Integer idImagen;
    
    @NotBlank(message = "La URL de la imagen es obligatoria")
    @Size(max = 1000, message = "La URL de la imagen no puede superar los 1000 caracteres")
    @Column(name = "url", nullable = false)
    private String url;

    @NotNull (message = "El campo principal es obligatorio")
    @Column (name = "principal", nullable = false)
    private Boolean principal;
    
    @NotNull(message = "El ID del producto es obligatorio")
    @Column(name = "id_producto", nullable = false)
    private Integer idProducto;
}
