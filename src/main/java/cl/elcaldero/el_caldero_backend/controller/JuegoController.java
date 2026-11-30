package cl.elcaldero.el_caldero_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.elcaldero.el_caldero_backend.dto.JuegoDTO;
import cl.elcaldero.el_caldero_backend.service.JuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Juegos", description = "Consulta del catalogo y gestion administrativa de juegos")
@RestController
@RequestMapping("/api/v1/juegos")
public class JuegoController {

    private final JuegoService juegoService;

    public JuegoController(JuegoService juegoService) {
        this.juegoService = juegoService;
    }

    @Operation(
        summary = "Listar juegos",
        description = "Obtiene el listado de juegos disponibles. Acceso publico."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<JuegoDTO> listarJuegos() {
        return juegoService.listarJuegos();
    }

    @Operation(
        summary = "Registrar juego",
        description = "Registra un nuevo juego. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "201", description = "Juego registrado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o juego duplicado", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @PostMapping
    public ResponseEntity<JuegoDTO> guardarJuego(@Valid @RequestBody JuegoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(juegoService.guardarJuego(dto));
    }

    @Operation(
        summary = "Actualizar juego",
        description = "Modifica los datos de un juego existente. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Juego actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o juego duplicado", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Juego no encontrado", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<JuegoDTO> actualizarJuego(@PathVariable Integer id, @Valid @RequestBody JuegoDTO dto) {
        JuegoDTO actualizado = juegoService.actualizarJuego(id, dto);
        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizado);
    }

    @Operation(
        summary = "Eliminar juego",
        description = "Elimina un juego existente si no posee expansiones asociadas. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "204", description = "Juego eliminado correctamente", content = @Content)
    @ApiResponse(responseCode = "400", description = "El juego posee expansiones asociadas", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Juego no encontrado", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarJuego(@PathVariable Integer id) {
        if (juegoService.eliminarJuego(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}