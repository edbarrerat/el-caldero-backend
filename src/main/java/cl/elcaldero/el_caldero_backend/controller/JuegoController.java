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

import cl.elcaldero.el_caldero_backend.model.Juego;
import cl.elcaldero.el_caldero_backend.service.JuegoService;
import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/v1/juegos")
public class JuegoController {

    private final JuegoService juegoService;

    public JuegoController(JuegoService juegoService) {
        this.juegoService = juegoService;
    }

    @GetMapping
    public List<Juego> listarJuegos() {
        return juegoService.listarJuegos();
    }

    @PostMapping
    public ResponseEntity<Juego> guardarJuego(@Valid @RequestBody Juego juego) {
        return ResponseEntity.status(201).body(juegoService.guardarJuego(juego));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Juego> actualizarJuego(@PathVariable Integer id, @Valid @RequestBody Juego juego) {
        Juego actualizado = juegoService.actualizarJuego(id, juego);
        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarJuego(@PathVariable Integer id) {
        if (juegoService.eliminarJuego(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}