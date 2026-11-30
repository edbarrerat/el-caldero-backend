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

@RestController
@RequestMapping("/api/v1/contactos")
public class ContactoController {

    private final ContactoService contactoService;

    public ContactoController(ContactoService contactoService) {
        this.contactoService = contactoService;
    }

    @GetMapping
    public List<ContactoRespuestaDTO> listarContactos() {
        return contactoService.listarContactos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactoRespuestaDTO> buscarContacto(
            @PathVariable Integer id) {

        return ResponseEntity.ok(contactoService.buscarContacto(id));
    }

    @PostMapping
    public ResponseEntity<ContactoRespuestaDTO> crearContacto(
            @Valid @RequestBody CrearContactoDTO dto) {

        ContactoRespuestaDTO nuevoContacto = contactoService.crearContacto(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoContacto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContactoRespuestaDTO> actualizarContacto(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarContactoDTO dto) {

        return ResponseEntity.ok(contactoService.actualizarContacto(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarContacto(@PathVariable Integer id) {
        contactoService.eliminarContacto(id);

        return ResponseEntity.noContent().build();
    }
}