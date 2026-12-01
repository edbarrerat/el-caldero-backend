package cl.elcaldero.el_caldero_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.elcaldero.el_caldero_backend.dto.ImagenesDTO;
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

    private ImagenesDTO convertirADTO(Imagenes imagen) {
        ImagenesDTO dto = new ImagenesDTO();
        dto.setIdImagen(imagen.getIdImagen());
        dto.setUrl(imagen.getUrl());
        dto.setPrincipal(imagen.getPrincipal());
        dto.setIdProducto(imagen.getIdProducto());
        return dto;
    }

    public List<ImagenesDTO> listarImagenes() {
        return imagenesRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    public List<ImagenesDTO> listarImagenesPorProducto(Integer idProducto) {
        return imagenesRepository.findByIdProducto(idProducto).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional
    public ImagenesDTO guardarImagen(ImagenesDTO dto) {
        if (!productoRepository.existsById(dto.getIdProducto())) {
            throw new IllegalArgumentException("El producto indicado no existe");
        }
        if (Boolean.TRUE.equals(dto.getPrincipal())) {
            desmarcarPrincipalAnterior(dto.getIdProducto());
        }
        Imagenes imagen = new Imagenes();
        imagen.setUrl(dto.getUrl().trim());
        imagen.setPrincipal(dto.getPrincipal());
        imagen.setIdProducto(dto.getIdProducto());
        return convertirADTO(imagenesRepository.save(imagen));
    }

    @Transactional
    public ImagenesDTO actualizarImagen(Integer id, ImagenesDTO dto) {
        Imagenes existente = imagenesRepository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        if (!productoRepository.existsById(dto.getIdProducto())) {
            throw new IllegalArgumentException("El producto indicado no existe");
        }
        if (Boolean.TRUE.equals(dto.getPrincipal())) {
            desmarcarPrincipalAnterior(dto.getIdProducto());
        }
        existente.setUrl(dto.getUrl().trim());
        existente.setPrincipal(dto.getPrincipal());
        existente.setIdProducto(dto.getIdProducto());
        return convertirADTO(imagenesRepository.save(existente));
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