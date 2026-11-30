package cl.elcaldero.el_caldero_backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import cl.elcaldero.el_caldero_backend.model.Comuna;
import cl.elcaldero.el_caldero_backend.repository.ComunaRepository;
import cl.elcaldero.el_caldero_backend.repository.DireccionRepository;
import cl.elcaldero.el_caldero_backend.repository.RegionRepository;

@Service
public class ComunaService {

    private final ComunaRepository comunaRepository;
    private final RegionRepository regionRepository;
    private final DireccionRepository direccionRepository;

    public ComunaService(ComunaRepository comunaRepository, RegionRepository regionRepository, DireccionRepository direccionRepository) {
        this.comunaRepository = comunaRepository;
        this.regionRepository = regionRepository;
        this.direccionRepository = direccionRepository;
    }

    public List<Comuna> listarComunas() {
        return comunaRepository.findAll();
    }

    public List<Comuna> listarComunasPorRegion(Integer idRegion) {
        return comunaRepository.findByIdRegion(idRegion);
    }

    public Comuna guardarComuna(Comuna comuna) {
        if (!regionRepository.existsById(comuna.getIdRegion())) {
            throw new IllegalArgumentException("La región indicada no existe");
        }
        return comunaRepository.save(comuna);
    }

    public Comuna actualizarComuna(Integer id, Comuna comuna) {
        Comuna existente = comunaRepository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        if (!regionRepository.existsById(comuna.getIdRegion())) {
            throw new IllegalArgumentException("La región indicada no existe");
        }
        existente.setNombre(comuna.getNombre());
        existente.setIdRegion(comuna.getIdRegion());
        return comunaRepository.save(existente);
    }

    public boolean eliminarComuna(Integer id) {
        if (!comunaRepository.existsById(id)) {
            return false;
        }
        if (!direccionRepository.findByIdComuna(id).isEmpty()) {
            throw new IllegalArgumentException("No se puede eliminar la comuna porque tiene direcciones asociadas");
        }
        comunaRepository.deleteById(id);
        return true;
    }
}