package cl.elcaldero.el_caldero_backend.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import cl.elcaldero.el_caldero_backend.model.Expansion;
import cl.elcaldero.el_caldero_backend.service.ExpansionService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/expansiones")
public class ExpansionController {

    private final ExpansionService expansionService;

    public ExpansionController(ExpansionService expansionService) {
        this.expansionService = expansionService;
    }

    @GetMapping
    public List<Expansion> listarExpansiones() {
        return expansionService.listarExpansiones();
    }

    @GetMapping("/juego/{idJuego}")
    public List<Expansion> listarExpansionesPorJuego(@PathVariable Integer idJuego) {
        return expansionService.listarExpansionesPorJuego(idJuego);
    }

    @PostMapping
    public ResponseEntity<Expansion> guardarExpansion(@Valid @RequestBody Expansion expansion) {
        return ResponseEntity.status(201).body(expansionService.guardarExpansion(expansion));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Expansion> actualizarExpansion(@PathVariable Integer id, @Valid @RequestBody Expansion expansion) {
        Expansion actualizada = expansionService.actualizarExpansion(id, expansion);
        if (actualizada == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarExpansion(@PathVariable Integer id) {
        if (expansionService.eliminarExpansion(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}