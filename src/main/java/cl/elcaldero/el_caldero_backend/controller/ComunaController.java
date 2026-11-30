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

import cl.elcaldero.el_caldero_backend.dto.ComunaDTO;
import cl.elcaldero.el_caldero_backend.service.ComunaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Comunas", description = "Consulta y gestion administrativa de comunas")
@RestController
@RequestMapping("/api/v1/comunas")
public class ComunaController {

    private final ComunaService comunaService;

    public ComunaController(ComunaService comunaService) {
        this.comunaService = comunaService;
    }

    @Operation(
        summary = "Listar comunas",
        description = "Obtiene el listado completo de comunas. Acceso publico."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<ComunaDTO> listarComunas() {
        return comunaService.listarComunas();
    }

    @Operation(
        summary = "Listar comunas por region",
        description = "Obtiene las comunas pertenecientes a una region especifica. Acceso publico."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping("/region/{idRegion}")
    public List<ComunaDTO> listarComunasPorRegion(@PathVariable Integer idRegion) {
        return comunaService.listarComunasPorRegion(idRegion);
    }

    @Operation(
        summary = "Registrar comuna",
        description = "Registra una nueva comuna asociada a una region. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "201", description = "Comuna registrada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos, region inexistente o comuna duplicada", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @PostMapping
    public ResponseEntity<ComunaDTO> guardarComuna(@Valid @RequestBody ComunaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(comunaService.guardarComuna(dto));
    }

    @Operation(
        summary = "Actualizar comuna",
        description = "Modifica los datos de una comuna existente. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Comuna actualizada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos, region inexistente o comuna duplicada", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Comuna no encontrada", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<ComunaDTO> actualizarComuna(@PathVariable Integer id, @Valid @RequestBody ComunaDTO dto) {
        ComunaDTO actualizada = comunaService.actualizarComuna(id, dto);
        if (actualizada == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizada);
    }

    @Operation(
        summary = "Eliminar comuna",
        description = "Elimina una comuna existente si no posee direcciones asociadas. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "204", description = "Comuna eliminada correctamente", content = @Content)
    @ApiResponse(responseCode = "400", description = "La comuna posee direcciones asociadas", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Comuna no encontrada", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarComuna(@PathVariable Integer id) {
        if (comunaService.eliminarComuna(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}