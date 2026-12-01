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

import cl.elcaldero.el_caldero_backend.dto.CrearContactoDTO;
import cl.elcaldero.el_caldero_backend.dto.ActualizarContactoDTO;
import cl.elcaldero.el_caldero_backend.dto.ContactoRespuestaDTO;
import cl.elcaldero.el_caldero_backend.service.ContactoService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;

@Tag(name = "Contactos", description = "Gestion de los numeros telefonicos asociados a los usuarios")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
@ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
@RestController
@RequestMapping("/api/v1/contactos")
public class ContactoController {

    private final ContactoService contactoService;

    public ContactoController(ContactoService contactoService) {
        this.contactoService = contactoService;
    }

    @Operation(
        summary = "Listar contactos",
        description = "El administrador puede consultar todos los contactos. El cliente solamente puede consultar los propios."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<ContactoRespuestaDTO> listarContactos() {
        return contactoService.listarContactos();
    }

    @Operation(
        summary = "Buscar contacto por ID",
        description = "Obtiene un contacto determinado. El administrador puede consultar cualquier contacto y el cliente solamente los propios."
    )
    @ApiResponse(responseCode = "200", description = "Contacto encontrado")
    @ApiResponse(responseCode = "404", description = "Contacto no encontrado", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<ContactoRespuestaDTO> buscarContacto(
            @PathVariable Integer id) {

        return ResponseEntity.ok(contactoService.buscarContacto(id));
    }

    @Operation(
        summary = "Registrar contacto",
        description = "Registra un numero telefonico. El cliente registra contactos para su propia cuenta. El administrador debe indicar el identificador del usuario destinatario."
    )
    @ApiResponse(responseCode = "201", description = "Contacto registrado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o usuario destinatario no indicado", content = @Content)
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    @ApiResponse(responseCode = "409", description = "Telefono duplicado para el mismo usuario", content = @Content)
    @PostMapping
    public ResponseEntity<ContactoRespuestaDTO> crearContacto(
            @Valid @RequestBody CrearContactoDTO dto) {

        ContactoRespuestaDTO nuevoContacto = contactoService.crearContacto(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoContacto);
    }

    @Operation(
        summary = "Actualizar contacto",
        description = "Modifica el numero telefonico de un contacto sin cambiar su propietario. El administrador puede modificar cualquier contacto y el cliente solamente los propios."
    )
    @ApiResponse(responseCode = "200", description = "Contacto actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @ApiResponse(responseCode = "404", description = "Contacto no encontrado", content = @Content)
    @ApiResponse(responseCode = "409", description = "Telefono duplicado para el mismo usuario", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<ContactoRespuestaDTO> actualizarContacto(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarContactoDTO dto) {

        return ResponseEntity.ok(contactoService.actualizarContacto(id, dto));
    }

    @Operation(
        summary = "Eliminar contacto",
        description = "Elimina fisicamente un contacto. El administrador puede eliminar cualquier contacto y el cliente solamente los propios."
    )
    @ApiResponse(responseCode = "204", description = "Contacto eliminado correctamente", content = @Content)
    @ApiResponse(responseCode = "404", description = "Contacto no encontrado", content = @Content)
        @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarContacto(@PathVariable Integer id) {
        contactoService.eliminarContacto(id);

        return ResponseEntity.noContent().build();
    }
}