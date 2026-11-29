package cl.elcaldero.el_caldero_backend.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.elcaldero.el_caldero_backend.model.Comuna;
import cl.elcaldero.el_caldero_backend.service.ComunaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/comunas")
public class ComunaController {

    private final ComunaService comunaService;

    public ComunaController(ComunaService comunaService) {
        this.comunaService = comunaService;
    }

    @GetMapping
    public List<Comuna> listarComunas() {
        return comunaService.listarComunas();
    }

    @GetMapping("/region/{idRegion}")
    public List<Comuna> listarComunasPorRegion(@PathVariable Integer idRegion) {
        return comunaService.listarComunasPorRegion(idRegion);
    }

    @PostMapping
    public ResponseEntity<Comuna> guardarComuna(@Valid @RequestBody Comuna comuna) {
        return ResponseEntity.status(201).body(comunaService.guardarComuna(comuna));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Comuna> actualizarComuna(@PathVariable Integer id, @Valid @RequestBody Comuna comuna) {
        Comuna actualizada = comunaService.actualizarComuna(id, comuna);
        if (actualizada == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarComuna(@PathVariable Integer id) {
        if (comunaService.eliminarComuna(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}