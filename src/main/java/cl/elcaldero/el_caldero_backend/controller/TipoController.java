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

import cl.elcaldero.el_caldero_backend.dto.TipoDTO;
import cl.elcaldero.el_caldero_backend.service.TipoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Tipos", description = "Consulta del catalogo y gestion administrativa de tipos de producto")
@RestController
@RequestMapping("/api/v1/tipos")
public class TipoController {

    private final TipoService tipoService;

    public TipoController(TipoService tipoService) {
        this.tipoService = tipoService;
    }

    @Operation(
        summary = "Listar tipos",
        description = "Obtiene el listado de tipos de producto disponibles. Acceso publico."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<TipoDTO> listarTipos() {
        return tipoService.listarTipos();
    }

    @Operation(
        summary = "Registrar tipo",
        description = "Registra un nuevo tipo de producto. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "201", description = "Tipo registrado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o tipo duplicado", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @PostMapping
    public ResponseEntity<TipoDTO> guardarTipo(@Valid @RequestBody TipoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tipoService.guardarTipo(dto));
    }

    @Operation(
        summary = "Actualizar tipo",
        description = "Modifica los datos de un tipo de producto existente. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Tipo actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o tipo duplicado", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Tipo no encontrado", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<TipoDTO> actualizarTipo(@PathVariable Integer id, @Valid @RequestBody TipoDTO dto) {
        TipoDTO actualizado = tipoService.actualizarTipo(id, dto);
        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizado);
    }

    @Operation(
        summary = "Eliminar tipo",
        description = "Elimina un tipo de producto existente. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "204", description = "Tipo eliminado correctamente", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Tipo no encontrado", content = @Content)
    @ApiResponse(responseCode = "409", description = "El tipo esta asociado a productos existentes", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTipo(@PathVariable Integer id) {
        if (tipoService.eliminarTipo(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}