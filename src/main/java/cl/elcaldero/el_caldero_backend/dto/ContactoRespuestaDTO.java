package cl.elcaldero.el_caldero_backend.dto;

import lombok.Data;

@Data
public class ContactoRespuestaDTO {

    private Integer idContacto;
    private String telefono;
    private Integer idUsuario;
}