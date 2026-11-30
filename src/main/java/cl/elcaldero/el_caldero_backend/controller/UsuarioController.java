package cl.elcaldero.el_caldero_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;

import cl.elcaldero.el_caldero_backend.dto.RegistroUsuarioDTO;
import cl.elcaldero.el_caldero_backend.dto.UsuarioRespuestaDTO;
import cl.elcaldero.el_caldero_backend.dto.ActualizarUsuarioDTO;
import cl.elcaldero.el_caldero_backend.dto.ActualizarRolUsuarioDTO;
import cl.elcaldero.el_caldero_backend.dto.ActualizarEstadoUsuarioDTO;
import cl.elcaldero.el_caldero_backend.service.UsuarioService;

import jakarta.validation.Valid;

@Tag(name = "Usuarios", description = "Registro y gestion administrativa de usuarios")
@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Operation(
        summary = "Listar usuarios",
        description = "Obtiene todos los usuarios registrados. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @GetMapping
    public List<UsuarioRespuestaDTO> listarUsuarios() {
        return usuarioService.listarUsuarios();
    }

    @Operation(
        summary = "Buscar usuario por ID",
        description = "Obtiene los datos de un usuario determinado. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Usuario encontrado")
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioRespuestaDTO> buscarUsuario(@PathVariable Integer id) {
        UsuarioRespuestaDTO usuario = usuarioService.buscarUsuario(id);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(usuario);
    }

    @Operation(
        summary = "Registrar cliente",
        description = "Registra un nuevo usuario con el rol CLIENTE. No requiere autenticacion."
    )
    @ApiResponse(responseCode = "201", description = "Usuario registrado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @ApiResponse(responseCode = "409", description = "Correo electronico ya registrado", content = @Content)
    @PostMapping("/registro")
    public ResponseEntity<UsuarioRespuestaDTO> registrarUsuario(@Valid @RequestBody RegistroUsuarioDTO dto) {
        UsuarioRespuestaDTO nuevoUsuario = usuarioService.registrarUsuario(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoUsuario);
    }

    @Operation(
        summary = "Actualizar datos del usuario",
        description = "Permite modificar el nombre y correo electronico de un usuario. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    @ApiResponse(responseCode = "409", description = "Correo electronico ya registrado", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioRespuestaDTO> actualizarUsuario(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarUsuarioDTO dto) {

        return ResponseEntity.ok(usuarioService.actualizarUsuario(id, dto));
    }

    @Operation(
        summary = "Actualizar rol del usuario",
        description = "Permite asignar un rol existente a otro usuario. El administrador no puede modificar su propio rol."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Rol actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes o modificacion del rol propio", content = @Content)
    @ApiResponse(responseCode = "404", description = "Usuario o rol no encontrado", content = @Content)
    @PatchMapping("/{id}/rol")
    public ResponseEntity<UsuarioRespuestaDTO> actualizarRolUsuario(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarRolUsuarioDTO dto) {

        return ResponseEntity.ok(usuarioService.actualizarRolUsuario(id, dto));
    }

    @Operation(
        summary = "Activar o desactivar usuario",
        description = "Permite al administrador modificar el estado de otro usuario. La desactivacion revoca sus sesiones Refresh Token."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes o modificacion del estado propio", content = @Content)
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    @PatchMapping("/{id}/estado")
    public ResponseEntity<UsuarioRespuestaDTO> actualizarEstadoUsuario(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarEstadoUsuarioDTO dto) {

        return ResponseEntity.ok(usuarioService.actualizarEstadoUsuario(id, dto));
    }
}