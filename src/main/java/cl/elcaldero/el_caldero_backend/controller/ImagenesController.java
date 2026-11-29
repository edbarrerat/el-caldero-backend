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
import cl.elcaldero.el_caldero_backend.model.Imagenes;
import cl.elcaldero.el_caldero_backend.service.ImagenesService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/imagenes")
public class ImagenesController {

    private final ImagenesService imagenesService;

    public ImagenesController(ImagenesService imagenesService) {
        this.imagenesService = imagenesService;
    }

    @GetMapping
    public List<Imagenes> listarImagenes() {
        return imagenesService.listarImagenes();
    }

    @GetMapping("/producto/{idProducto}")
    public List<Imagenes> listarImagenesPorProducto(@PathVariable Integer idProducto) {
        return imagenesService.listarImagenesPorProducto(idProducto);
    }

    @PostMapping
    public ResponseEntity<Imagenes> guardarImagen(@Valid @RequestBody Imagenes imagen) {
        return ResponseEntity.status(201).body(imagenesService.guardarImagen(imagen));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Imagenes> actualizarImagen(@PathVariable Integer id, @Valid @RequestBody Imagenes imagen) {
        Imagenes actualizada = imagenesService.actualizarImagen(id, imagen);
        if (actualizada == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarImagen(@PathVariable Integer id) {
        if (imagenesService.eliminarImagen(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}