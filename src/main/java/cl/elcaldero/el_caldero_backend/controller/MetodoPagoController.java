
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

import cl.elcaldero.el_caldero_backend.dto.MetodoPagoDTO;
import cl.elcaldero.el_caldero_backend.service.MetodoPagoService;
import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;

@Tag(name = "Metodos de pago", description = "Consulta y gestion de los metodos de pago disponibles")
@RestController
@RequestMapping("/api/v1/metodos-pago")
public class MetodoPagoController {

    private final MetodoPagoService metodoPagoService;

    public MetodoPagoController(MetodoPagoService metodoPagoService) {
        this.metodoPagoService = metodoPagoService;
    }

    @Operation(
        summary = "Listar metodos de pago",
        description = "Obtiene los metodos de pago registrados. Acceso publico."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<MetodoPagoDTO> listarMetodosPago() {
        return metodoPagoService.listarMetodosPago();
    }

    @Operation(
        summary = "Registrar metodo de pago",
        description = "Registra un nuevo metodo de pago. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "201", description = "Metodo de pago registrado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @PostMapping
    public ResponseEntity<MetodoPagoDTO> guardarMetodoPago(@Valid @RequestBody MetodoPagoDTO dto) {
        MetodoPagoDTO nuevoMetodoPago = metodoPagoService.guardarMetodoPago(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoMetodoPago);
    }

    @Operation(
        summary = "Actualizar metodo de pago",
        description = "Modifica un metodo de pago existente. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Metodo de pago actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Metodo de pago no encontrado", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<MetodoPagoDTO> actualizarMetodoPago(@PathVariable Integer id, @Valid @RequestBody MetodoPagoDTO dto) {
        MetodoPagoDTO metodoPagoActualizado = metodoPagoService.actualizarMetodoPago(id, dto);

        if (metodoPagoActualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(metodoPagoActualizado);
    }

    @Operation(
        summary = "Eliminar metodo de pago",
        description = "Solicita la eliminacion de un metodo de pago. Acceso exclusivo del administrador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "204", description = "Metodo de pago eliminado correctamente", content = @Content)
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
    @ApiResponse(responseCode = "404", description = "Metodo de pago no encontrado", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMetodoPago(@PathVariable Integer id) {
        boolean eliminado = metodoPagoService.eliminarMetodoPago(id);

        if (!eliminado) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
