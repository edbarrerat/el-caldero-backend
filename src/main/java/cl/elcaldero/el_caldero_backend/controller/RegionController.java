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

import cl.elcaldero.el_caldero_backend.dto.RegionDTO;
import cl.elcaldero.el_caldero_backend.service.RegionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Regiones", description = "Consulta y gestion administrativa de regiones")
@RestController
@RequestMapping("/api/v1/regiones")
public class RegionController {

    private final RegionService regionService;

    public RegionController(RegionService regionService) {
        this.regionService = regionService;
    }

    @Operation(
        summary = "Listar regiones",
        description = "Obtiene el listado de regiones disponibles. Acceso publico."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<RegionDTO> listarRegiones() {
        return regionService.listarRegiones();
    }

    @Operation(
        summary = "Registrar region",
        description = "Registra una nueva region. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "201", description = "Region registrada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o region duplicada", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @PostMapping
    public ResponseEntity<RegionDTO> guardarRegion(@Valid @RequestBody RegionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(regionService.guardarRegion(dto));
    }

    @Operation(
        summary = "Actualizar region",
        description = "Modifica los datos de una region existente. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Region actualizada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o region duplicada", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Region no encontrada", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<RegionDTO> actualizarRegion(@PathVariable Integer id, @Valid @RequestBody RegionDTO dto) {
        RegionDTO actualizada = regionService.actualizarRegion(id, dto);
        if (actualizada == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizada);
    }

    @Operation(
        summary = "Eliminar region",
        description = "Elimina una region existente si no posee comunas asociadas. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "204", description = "Region eliminada correctamente", content = @Content)
    @ApiResponse(responseCode = "400", description = "La region posee comunas asociadas", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Region no encontrada", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRegion(@PathVariable Integer id) {
        if (regionService.eliminarRegion(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}