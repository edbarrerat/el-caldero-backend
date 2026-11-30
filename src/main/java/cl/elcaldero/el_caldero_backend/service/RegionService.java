package cl.elcaldero.el_caldero_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import cl.elcaldero.el_caldero_backend.dto.RegionDTO;
import cl.elcaldero.el_caldero_backend.model.Region;
import cl.elcaldero.el_caldero_backend.repository.ComunaRepository;
import cl.elcaldero.el_caldero_backend.repository.RegionRepository;

@Service
public class RegionService {

    private final RegionRepository regionRepository;
    private final ComunaRepository comunaRepository;

    public RegionService(RegionRepository regionRepository, ComunaRepository comunaRepository) {
        this.regionRepository = regionRepository;
        this.comunaRepository = comunaRepository;
    }

    private RegionDTO convertirADTO(Region region) {
        RegionDTO dto = new RegionDTO();
        dto.setIdRegion(region.getIdRegion());
        dto.setNombre(region.getNombre());
        return dto;
    }

    public List<RegionDTO> listarRegiones() {
        return regionRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    public RegionDTO guardarRegion(RegionDTO dto) {
        String nombreLimpio = dto.getNombre().trim();
        if (regionRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("La región ya existe");
        }
        Region region = new Region();
        region.setNombre(nombreLimpio);
        return convertirADTO(regionRepository.save(region));
    }

    public RegionDTO actualizarRegion(Integer id, RegionDTO dto) {
        Region existente = regionRepository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        String nombreLimpio = dto.getNombre().trim();
        if (!existente.getNombre().equalsIgnoreCase(nombreLimpio)
                && regionRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("La región ya existe");
        }
        existente.setNombre(nombreLimpio);
        return convertirADTO(regionRepository.save(existente));
    }

    public boolean eliminarRegion(Integer id) {
        if (!regionRepository.existsById(id)) {
            return false;
        }
        if (!comunaRepository.findByIdRegion(id).isEmpty()) {
            throw new IllegalArgumentException("No se puede eliminar la región porque tiene comunas asociadas");
        }
        regionRepository.deleteById(id);
        return true;
    }
}