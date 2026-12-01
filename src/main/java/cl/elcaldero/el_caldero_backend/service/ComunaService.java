package cl.elcaldero.el_caldero_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import cl.elcaldero.el_caldero_backend.dto.ComunaDTO;
import cl.elcaldero.el_caldero_backend.model.Comuna;
import cl.elcaldero.el_caldero_backend.repository.ComunaRepository;
import cl.elcaldero.el_caldero_backend.repository.DireccionRepository;
import cl.elcaldero.el_caldero_backend.repository.RegionRepository;

@Service
public class ComunaService {

    private final ComunaRepository comunaRepository;
    private final RegionRepository regionRepository;
    private final DireccionRepository direccionRepository;

    public ComunaService(ComunaRepository comunaRepository,
                         RegionRepository regionRepository,
                         DireccionRepository direccionRepository) {
        this.comunaRepository = comunaRepository;
        this.regionRepository = regionRepository;
        this.direccionRepository = direccionRepository;
    }

    private ComunaDTO convertirADTO(Comuna comuna) {
        ComunaDTO dto = new ComunaDTO();
        dto.setIdComuna(comuna.getIdComuna());
        dto.setNombre(comuna.getNombre());
        dto.setIdRegion(comuna.getIdRegion());
        return dto;
    }

    public List<ComunaDTO> listarComunas() {
        return comunaRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    public List<ComunaDTO> listarComunasPorRegion(Integer idRegion) {
        return comunaRepository.findByIdRegion(idRegion).stream()
                .map(this::convertirADTO)
                .toList();
    }

    public ComunaDTO guardarComuna(ComunaDTO dto) {
        if (!regionRepository.existsById(dto.getIdRegion())) {
            throw new IllegalArgumentException("La región indicada no existe");
        }
        Comuna comuna = new Comuna();
        comuna.setNombre(dto.getNombre().trim());
        comuna.setIdRegion(dto.getIdRegion());
        return convertirADTO(comunaRepository.save(comuna));
    }

    public ComunaDTO actualizarComuna(Integer id, ComunaDTO dto) {
        Comuna existente = comunaRepository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        if (!regionRepository.existsById(dto.getIdRegion())) {
            throw new IllegalArgumentException("La región indicada no existe");
        }
        existente.setNombre(dto.getNombre().trim());
        existente.setIdRegion(dto.getIdRegion());
        return convertirADTO(comunaRepository.save(existente));
    }

    public boolean eliminarComuna(Integer id) {
        if (!comunaRepository.existsById(id)) {
            return false;
        }
        if (!direccionRepository.findByIdComunaAndActivoTrue(id).isEmpty()) {
            throw new IllegalArgumentException("No se puede eliminar la comuna porque tiene direcciones asociadas");
        }
        comunaRepository.deleteById(id);
        return true;
    }
}