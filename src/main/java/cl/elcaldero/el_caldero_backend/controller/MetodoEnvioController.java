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

import cl.elcaldero.el_caldero_backend.dto.MetodoEnvioDTO;
import cl.elcaldero.el_caldero_backend.service.MetodoEnvioService;
import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;

@Tag(name = "Metodos de envio", description = "Consulta y gestion de los metodos de envio disponibles")
@RestController
@RequestMapping("/api/v1/metodos-envio")
public class MetodoEnvioController {

    private final MetodoEnvioService metodoEnvioService;

    public MetodoEnvioController(MetodoEnvioService metodoEnvioService) {
        this.metodoEnvioService = metodoEnvioService;
    }

    @Operation(
        summary = "Listar metodos de envio",
        description = "Obtiene los metodos de envio registrados. Acceso publico."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<MetodoEnvioDTO> listarMetodosEnvio() {
        return metodoEnvioService.listarMetodosEnvio();
    }

    @Operation(
        summary = "Registrar metodo de envio",
        description = "Registra un nuevo metodo de envio. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "201", description = "Metodo de envio registrado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @PostMapping
    public ResponseEntity<MetodoEnvioDTO> guardarMetodoEnvio(@Valid @RequestBody MetodoEnvioDTO dto) {
        MetodoEnvioDTO nuevoMetodoEnvio = metodoEnvioService.guardarMetodoEnvio(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoMetodoEnvio);
    }

    @Operation(
        summary = "Actualizar metodo de envio",
        description = "Modifica un metodo de envio existente. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Metodo de envio actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Metodo de envio no encontrado", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<MetodoEnvioDTO> actualizarMetodoEnvio(@PathVariable Integer id, @Valid @RequestBody MetodoEnvioDTO dto) {
        MetodoEnvioDTO metodoEnvioActualizado = metodoEnvioService.actualizarMetodoEnvio(id, dto);

        if (metodoEnvioActualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(metodoEnvioActualizado);
    }

    @Operation(
        summary = "Eliminar metodo de envio",
        description = "Solicita la eliminacion de un metodo de envio. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "204", description = "Metodo de envio eliminado correctamente", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Metodo de envio no encontrado", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMetodoEnvio(@PathVariable Integer id) {
        boolean eliminado = metodoEnvioService.eliminarMetodoEnvio(id);

        if (!eliminado) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
