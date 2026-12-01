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

import cl.elcaldero.el_caldero_backend.dto.ActualizarDireccionDTO;
import cl.elcaldero.el_caldero_backend.dto.CrearDireccionDTO;
import cl.elcaldero.el_caldero_backend.dto.DireccionRespuestaDTO;
import cl.elcaldero.el_caldero_backend.service.DireccionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Direcciones", description = "Gestion de direcciones de despacho asociadas a los usuarios")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
@ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
@RestController
@RequestMapping("/api/v1/direcciones")
public class DireccionController {

    private final DireccionService direccionService;

    public DireccionController(DireccionService direccionService) {
        this.direccionService = direccionService;
    }

    @Operation(
        summary = "Listar direcciones",
        description = "El administrador puede consultar todas las direcciones activas. El cliente solamente puede consultar las propias."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<DireccionRespuestaDTO> listarDirecciones() {
        return direccionService.listarDirecciones();
    }

    @Operation(
        summary = "Buscar direccion por ID",
        description = "Obtiene una direccion determinada. El administrador puede consultar cualquier direccion y el cliente solamente las propias."
    )
    @ApiResponse(responseCode = "200", description = "Direccion encontrada")
    @ApiResponse(responseCode = "404", description = "Direccion no encontrada", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<DireccionRespuestaDTO> buscarDireccion(@PathVariable Integer id) {
        return ResponseEntity.ok(direccionService.buscarDireccion(id));
    }

    @Operation(
        summary = "Registrar direccion",
        description = "Registra una direccion de despacho y la establece como direccion actual del usuario. Las direcciones activas anteriores se desactivan. El cliente registra su propia direccion y el administrador debe indicar el usuario destinatario."
    )
    @ApiResponse(responseCode = "201", description = "Direccion registrada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos, comuna inexistente o usuario no indicado", content = @Content)
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    @PostMapping
    public ResponseEntity<DireccionRespuestaDTO> crearDireccion(@Valid @RequestBody CrearDireccionDTO dto) {
        DireccionRespuestaDTO nueva = direccionService.crearDireccion(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    @Operation(
        summary = "Actualizar direccion",
        description = "Actualiza la direccion actual del usuario. Si fue utilizada en pedidos anteriores, se conserva inactiva y se crea una nueva direccion."
    )
    @ApiResponse(responseCode = "200", description = "Direccion actualizada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o comuna inexistente", content = @Content)
    @ApiResponse(responseCode = "404", description = "Direccion no encontrada", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<DireccionRespuestaDTO> actualizarDireccion(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarDireccionDTO dto) {
        return ResponseEntity.ok(direccionService.actualizarDireccion(id, dto));
    }

    @Operation(
        summary = "Eliminar direccion",
        description = "Elimina una direccion. Si fue utilizada en pedidos anteriores se desactiva logicamente; en caso contrario se elimina fisicamente."
    )
    @ApiResponse(responseCode = "204", description = "Direccion eliminada correctamente", content = @Content)
    @ApiResponse(responseCode = "404", description = "Direccion no encontrada", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDireccion(@PathVariable Integer id) {
        direccionService.eliminarDireccion(id);
        return ResponseEntity.noContent().build();
    }
}