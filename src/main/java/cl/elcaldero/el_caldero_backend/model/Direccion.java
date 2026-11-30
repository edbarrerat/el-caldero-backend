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
@Table(name = "direccion")
public class Direccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_direccion")
    private Integer idDireccion;

    @NotBlank(message = "La calle es obligatoria")
    @Size(max = 150, message = "La calle no puede superar los 150 caracteres")
    @Column(name = "calle", nullable = false)
    private String calle;

    @NotBlank(message = "El número es obligatorio")
    @Size(max = 20, message = "El número no puede superar los 20 caracteres")
    @Column(name = "numero", nullable = false)
    private String numero;

    @Size(max = 50, message = "El departamento no puede superar los 50 caracteres")
    @Column(name = "departamento")
    private String departamento;

    @Size(max = 255, message = "La referencia no puede superar los 255 caracteres")
    @Column(name = "referencia")
    private String referencia;

    @NotNull(message = "La comuna es obligatoria")
    @Column(name = "id_comuna", nullable = false)
    private Integer idComuna;

    @NotNull(message = "El usuario es obligatorio")
    @Column(name = "id_usuario", nullable = false)
    private Integer idUsuario;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;
}