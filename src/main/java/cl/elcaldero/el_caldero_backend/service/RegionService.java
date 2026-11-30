package cl.elcaldero.el_caldero_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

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

    public List<Region> listarRegiones() {
        return regionRepository.findAll();
    }

    public Region guardarRegion(Region region) {
        if(regionRepository.existsByNombreIgnoreCase(region.getNombre().trim())) {
            throw new IllegalArgumentException("La región ya existe");
        }
        return regionRepository.save(region);
    }

    public Region actualizarRegion(Integer id, Region region) {
    Region existente = regionRepository.findById(id).orElse(null);
    if (existente == null) {
        return null;
    }
    String nombreLimpio = region.getNombre().trim();
    if (!existente.getNombre().equalsIgnoreCase(nombreLimpio) 
            && regionRepository.existsByNombreIgnoreCase(nombreLimpio)) {
        throw new IllegalArgumentException("La región ya existe");
    }
    existente.setNombre(nombreLimpio);
    return regionRepository.save(existente);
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

    

