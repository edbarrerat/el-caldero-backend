package cl.elcaldero.el_caldero_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;

import jakarta.validation.Valid;

import cl.elcaldero.el_caldero_backend.dto.RenovacionTokenDTO;
import cl.elcaldero.el_caldero_backend.dto.LoginUsuarioDTO;
import cl.elcaldero.el_caldero_backend.dto.AutenticacionRespuestaDTO;
import cl.elcaldero.el_caldero_backend.service.AutenticacionService;

@Tag(name = "Autenticacion", description = "Inicio, renovacion y cierre de sesiones")
@RestController
@RequestMapping("/api/v1/autenticacion")
public class AutenticacionController {

    private final AutenticacionService autenticacionService;

    public AutenticacionController(AutenticacionService autenticacionService) {
        this.autenticacionService = autenticacionService;
    }

    @Operation(
        summary = "Iniciar sesion",
        description = "Autentica al usuario mediante correo y contrasena. Devuelve un Access Token, un Refresh Token y los datos del usuario."
    )
    @ApiResponse(responseCode = "200", description = "Autenticacion exitosa")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Credenciales invalidas o usuario inactivo", content = @Content)
    @PostMapping("/login")
    public ResponseEntity<AutenticacionRespuestaDTO> iniciarSesion(
            @Valid @RequestBody LoginUsuarioDTO dto) {

        return ResponseEntity.ok(autenticacionService.iniciarSesion(dto));
    }

    @Operation(
        summary = "Renovar tokens",
        description = "Genera nuevos tokens mediante un Refresh Token valido y revoca el Refresh Token anterior. No requiere Access Token."
    )
    @ApiResponse(responseCode = "200", description = "Tokens renovados correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Refresh Token invalido, expirado o revocado, o usuario inactivo", content = @Content)
    @PostMapping("/refresh")
    public ResponseEntity<AutenticacionRespuestaDTO> renovarAutenticacion(
            @Valid @RequestBody RenovacionTokenDTO dto) {

        return ResponseEntity.ok(autenticacionService.renovarAutenticacion(dto));
    }

    @Operation(
        summary = "Cerrar sesion",
        description = "Revoca el Refresh Token proporcionado. El Access Token puede permanecer valido hasta su expiracion."
    )
    @ApiResponse(responseCode = "204", description = "Solicitud de cierre de sesion procesada", content = @Content)
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @PostMapping("/logout")
    public ResponseEntity<Void> cerrarSesion(
            @Valid @RequestBody RenovacionTokenDTO dto) {

        autenticacionService.cerrarSesion(dto);

        return ResponseEntity.noContent().build();
    }
}