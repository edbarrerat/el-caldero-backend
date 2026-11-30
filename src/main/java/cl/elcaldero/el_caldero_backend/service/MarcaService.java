package cl.elcaldero.el_caldero_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import cl.elcaldero.el_caldero_backend.dto.MarcaDTO;
import cl.elcaldero.el_caldero_backend.model.Marca;
import cl.elcaldero.el_caldero_backend.repository.MarcaRepository;

@Service
public class MarcaService {

    private final MarcaRepository marcaRepository;

    public MarcaService(MarcaRepository marcaRepository) {
        this.marcaRepository = marcaRepository;
    }

    private MarcaDTO convertirADTO(Marca marca) {
        MarcaDTO dto = new MarcaDTO();
        dto.setIdMarca(marca.getIdMarca());
        dto.setNombre(marca.getNombre());
        return dto;
    }

    public List<MarcaDTO> listarMarcas() {
        return marcaRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    public MarcaDTO guardarMarca(MarcaDTO dto) {
        String nombreLimpio = dto.getNombre().trim();
        if (marcaRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("Ya existe una marca con ese nombre");
        }
        Marca marca = new Marca();
        marca.setNombre(nombreLimpio);
        return convertirADTO(marcaRepository.save(marca));
    }

    public MarcaDTO actualizarMarca(Integer id, MarcaDTO dto) {
        Marca existente = marcaRepository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        String nombreLimpio = dto.getNombre().trim();
        if (!existente.getNombre().equalsIgnoreCase(nombreLimpio)
                && marcaRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("Ya existe una marca con ese nombre");
        }
        existente.setNombre(nombreLimpio);
        return convertirADTO(marcaRepository.save(existente));
    }

    public boolean eliminarMarca(Integer id) {
        if (marcaRepository.existsById(id)) {
            marcaRepository.deleteById(id);
            return true;
        }
        return false;
    }
}