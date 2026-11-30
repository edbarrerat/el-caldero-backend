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

import cl.elcaldero.el_caldero_backend.dto.EstadoDTO;
import cl.elcaldero.el_caldero_backend.service.EstadoService;
import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;


@Tag(name = "Estados", description = "Gestion administrativa de los estados de pedidos")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
@ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
@RestController
@RequestMapping("/api/v1/estados")
public class EstadoController {

    private final EstadoService estadoService;

    public EstadoController(EstadoService estadoService) {
        this.estadoService = estadoService;
    }

    @Operation(
        summary = "Listar estados",
        description = "Obtiene todos los estados registrados. Acceso exclusivo del administrador."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<EstadoDTO> listarEstados() {
        return estadoService.listarEstados();
    }

    @Operation(
        summary = "Registrar estado",
        description = "Registra un nuevo estado. Acceso exclusivo del administrador."
    )
    @ApiResponse(responseCode = "201", description = "Estado registrado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @PostMapping
    public ResponseEntity<EstadoDTO> guardarEstado(@Valid @RequestBody EstadoDTO dto) {
        EstadoDTO nuevoEstado = estadoService.guardarEstado(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoEstado);
    }

    @Operation(
        summary = "Actualizar estado",
        description = "Modifica un estado existente. Acceso exclusivo del administrador."
    )
    @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @ApiResponse(responseCode = "404", description = "Estado no encontrado", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<EstadoDTO> actualizarEstado(@PathVariable Integer id, @Valid @RequestBody EstadoDTO dto) {
        EstadoDTO estadoActualizado = estadoService.actualizarEstado(id, dto);

        if (estadoActualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(estadoActualizado);
    }

    @Operation(
        summary = "Eliminar estado",
        description = "Solicita la eliminacion de un estado. Acceso exclusivo del administrador."
    )
    @ApiResponse(responseCode = "204", description = "Estado eliminado correctamente", content = @Content)
    @ApiResponse(responseCode = "404", description = "Estado no encontrado", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarEstado(@PathVariable Integer id) {
        boolean eliminado = estadoService.eliminarEstado(id);

        if (!eliminado) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
