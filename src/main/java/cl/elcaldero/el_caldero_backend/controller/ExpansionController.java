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

import cl.elcaldero.el_caldero_backend.dto.ExpansionDTO;
import cl.elcaldero.el_caldero_backend.service.ExpansionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Expansiones", description = "Consulta del catalogo y gestion administrativa de expansiones")
@RestController
@RequestMapping("/api/v1/expansiones")
public class ExpansionController {

    private final ExpansionService expansionService;

    public ExpansionController(ExpansionService expansionService) {
        this.expansionService = expansionService;
    }

    @Operation(
        summary = "Listar expansiones",
        description = "Obtiene el listado de expansiones disponibles. Acceso publico."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<ExpansionDTO> listarExpansiones() {
        return expansionService.listarExpansiones();
    }

    @Operation(
        summary = "Listar expansiones por juego",
        description = "Obtiene las expansiones asociadas a un juego especifico. Acceso publico."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping("/juego/{idJuego}")
    public List<ExpansionDTO> listarExpansionesPorJuego(@PathVariable Integer idJuego) {
        return expansionService.listarExpansionesPorJuego(idJuego);
    }

    @Operation(
        summary = "Registrar expansion",
        description = "Registra una nueva expansion asociada a un juego. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "201", description = "Expansion registrada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos, juego inexistente o expansion duplicada", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @PostMapping
    public ResponseEntity<ExpansionDTO> guardarExpansion(@Valid @RequestBody ExpansionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(expansionService.guardarExpansion(dto));
    }

    @Operation(
        summary = "Actualizar expansion",
        description = "Modifica los datos de una expansion existente. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Expansion actualizada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos, juego inexistente o expansion duplicada", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Expansion no encontrada", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<ExpansionDTO> actualizarExpansion(@PathVariable Integer id, @Valid @RequestBody ExpansionDTO dto) {
        ExpansionDTO actualizada = expansionService.actualizarExpansion(id, dto);
        if (actualizada == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizada);
    }

    @Operation(
        summary = "Eliminar expansion",
        description = "Elimina una expansion existente. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "204", description = "Expansion eliminada correctamente", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Expansion no encontrada", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarExpansion(@PathVariable Integer id) {
        if (expansionService.eliminarExpansion(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}