package cl.elcaldero.el_caldero_backend.dto;

import lombok.Data;

@Data 
public class DireccionRespuestaDTO {

    private Integer idDireccion;
    private String calle;
    private String numero;
    private String departamento;
    private String referencia;
    private Integer idComuna;
    private Integer idUsuario;
    private Boolean activo;

    
}
