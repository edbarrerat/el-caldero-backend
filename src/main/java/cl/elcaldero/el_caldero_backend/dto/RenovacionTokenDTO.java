package cl.elcaldero.el_caldero_backend.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.Data;
import lombok.ToString;

@Data
public class RenovacionTokenDTO {

    @NotBlank
    @ToString.Exclude
    private String refreshToken;
}