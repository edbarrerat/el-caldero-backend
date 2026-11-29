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
import cl.elcaldero.el_caldero_backend.model.Tipo;
import cl.elcaldero.el_caldero_backend.service.TipoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tipos")
public class TipoController {

    private final TipoService tipoService;

    public TipoController(TipoService tipoService) {
        this.tipoService = tipoService;
    }

    @GetMapping
    public List<Tipo> listarTipos() {
        return tipoService.listarTipos();
    }

    @PostMapping
    public ResponseEntity<Tipo> guardarTipo(@Valid @RequestBody Tipo tipo) {
        return ResponseEntity.status(201).body(tipoService.guardarTipo(tipo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tipo> actualizarTipo(@PathVariable Integer id, @Valid @RequestBody Tipo tipo) {
        Tipo actualizado = tipoService.actualizarTipo(id, tipo);
        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTipo(@PathVariable Integer id) {
        if (tipoService.eliminarTipo(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}