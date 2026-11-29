package cl.elcaldero.el_caldero_backend.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import cl.elcaldero.el_caldero_backend.model.Direccion;
import cl.elcaldero.el_caldero_backend.service.DireccionService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/direcciones")
public class DireccionController {

    private final DireccionService direccionService;

    public DireccionController(DireccionService direccionService) {
        this.direccionService = direccionService;
    }

    @GetMapping
    public List<Direccion> listarDirecciones() {
        return direccionService.listarDirecciones();
    }

    @GetMapping("/comuna/{idComuna}")
    public List<Direccion> listarDireccionesPorComuna(@PathVariable Integer idComuna) {
        return direccionService.listarDireccionesPorComuna(idComuna);
    }

    @PostMapping
    public ResponseEntity<Direccion> guardarDireccion(@Valid @RequestBody Direccion direccion) {
        return ResponseEntity.status(201).body(direccionService.guardarDireccion(direccion));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Direccion> actualizarDireccion(@PathVariable Integer id, @Valid @RequestBody Direccion direccion) {
        Direccion actualizada = direccionService.actualizarDireccion(id, direccion);
        if (actualizada == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDireccion(@PathVariable Integer id) {
        if (direccionService.eliminarDireccion(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}