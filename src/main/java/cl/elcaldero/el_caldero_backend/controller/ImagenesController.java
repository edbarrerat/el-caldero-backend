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

import cl.elcaldero.el_caldero_backend.dto.ImagenesDTO;
import cl.elcaldero.el_caldero_backend.service.ImagenesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Imagenes", description = "Consulta y gestion administrativa de imagenes de productos")
@RestController
@RequestMapping("/api/v1/imagenes")
public class ImagenesController {

    private final ImagenesService imagenesService;

    public ImagenesController(ImagenesService imagenesService) {
        this.imagenesService = imagenesService;
    }

    @Operation(
        summary = "Listar imagenes",
        description = "Obtiene el listado completo de imagenes. Acceso publico."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<ImagenesDTO> listarImagenes() {
        return imagenesService.listarImagenes();
    }

    @Operation(
        summary = "Listar imagenes por producto",
        description = "Obtiene las imagenes asociadas a un producto especifico. Acceso publico."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping("/producto/{idProducto}")
    public List<ImagenesDTO> listarImagenesPorProducto(@PathVariable Integer idProducto) {
        return imagenesService.listarImagenesPorProducto(idProducto);
    }

    @Operation(
        summary = "Registrar imagen",
        description = "Registra una nueva imagen asociada a un producto. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "201", description = "Imagen registrada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o producto inexistente", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @PostMapping
    public ResponseEntity<ImagenesDTO> guardarImagen(@Valid @RequestBody ImagenesDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(imagenesService.guardarImagen(dto));
    }

    @Operation(
        summary = "Actualizar imagen",
        description = "Modifica los datos de una imagen existente. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Imagen actualizada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o producto inexistente", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Imagen no encontrada", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<ImagenesDTO> actualizarImagen(@PathVariable Integer id, @Valid @RequestBody ImagenesDTO dto) {
        ImagenesDTO actualizada = imagenesService.actualizarImagen(id, dto);
        if (actualizada == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizada);
    }

    @Operation(
        summary = "Eliminar imagen",
        description = "Elimina una imagen existente. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "204", description = "Imagen eliminada correctamente", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Imagen no encontrada", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarImagen(@PathVariable Integer id) {
        if (imagenesService.eliminarImagen(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}