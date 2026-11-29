package cl.elcaldero.el_caldero_backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cl.elcaldero.el_caldero_backend.model.Imagenes;
import cl.elcaldero.el_caldero_backend.repository.ImagenesRepository;
import cl.elcaldero.el_caldero_backend.repository.ProductoRepository;

@Service
public class ImagenesService {

    private final ImagenesRepository imagenesRepository;
    private final ProductoRepository productoRepository;

    public ImagenesService(ImagenesRepository imagenesRepository, ProductoRepository productoRepository) {
        this.imagenesRepository = imagenesRepository;
        this.productoRepository = productoRepository;
    }

    public List<Imagenes> listarImagenes() {
        return imagenesRepository.findAll();
    }

    public List<Imagenes> listarImagenesPorProducto(Integer idProducto) {
        return imagenesRepository.findByIdProducto(idProducto);
    }

    @Transactional
    public Imagenes guardarImagen(Imagenes imagen) {
        if (!productoRepository.existsById(imagen.getIdProducto())) {
            throw new IllegalArgumentException("El producto indicado no existe");
        }
        if (Boolean.TRUE.equals(imagen.getPrincipal())) {
            desmarcarPrincipalAnterior(imagen.getIdProducto());
        }
        return imagenesRepository.save(imagen);
    }

    @Transactional
    public Imagenes actualizarImagen(Integer id, Imagenes imagen) {
        Imagenes existente = imagenesRepository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        if (!productoRepository.existsById(imagen.getIdProducto())) {
            throw new IllegalArgumentException("El producto indicado no existe");
        }
        if (Boolean.TRUE.equals(imagen.getPrincipal())) {
            desmarcarPrincipalAnterior(imagen.getIdProducto());
        }
        existente.setUrl(imagen.getUrl());
        existente.setPrincipal(imagen.getPrincipal());
        existente.setIdProducto(imagen.getIdProducto());
        return imagenesRepository.save(existente);
    }

    public boolean eliminarImagen(Integer id) {
        if (imagenesRepository.existsById(id)) {
            imagenesRepository.deleteById(id);
            return true;
        }
        return false;
    }

    private void desmarcarPrincipalAnterior(Integer idProducto) {
        List<Imagenes> imagenesProducto = imagenesRepository.findByIdProducto(idProducto);
        for (Imagenes img : imagenesProducto) {
            if (Boolean.TRUE.equals(img.getPrincipal())) {
                img.setPrincipal(false);
                imagenesRepository.save(img);
            }
        }
    }
}