package cl.elcaldero.el_caldero_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import cl.elcaldero.el_caldero_backend.dto.ExpansionDTO;
import cl.elcaldero.el_caldero_backend.model.Expansion;
import cl.elcaldero.el_caldero_backend.repository.ExpansionRepository;
import cl.elcaldero.el_caldero_backend.repository.JuegoRepository;

@Service
public class ExpansionService {

    private final ExpansionRepository expansionRepository;
    private final JuegoRepository juegoRepository;

    public ExpansionService(ExpansionRepository expansionRepository, JuegoRepository juegoRepository) {
        this.expansionRepository = expansionRepository;
        this.juegoRepository = juegoRepository;
    }

    private ExpansionDTO convertirADTO(Expansion expansion) {
        ExpansionDTO dto = new ExpansionDTO();
        dto.setIdExpansion(expansion.getIdExpansion());
        dto.setNombre(expansion.getNombre());
        dto.setIdJuego(expansion.getIdJuego());
        return dto;
    }

    public List<ExpansionDTO> listarExpansiones() {
        return expansionRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    public List<ExpansionDTO> listarExpansionesPorJuego(Integer idJuego) {
        return expansionRepository.findByIdJuego(idJuego).stream()
                .map(this::convertirADTO)
                .toList();
    }

    public ExpansionDTO guardarExpansion(ExpansionDTO dto) {
        if (!juegoRepository.existsById(dto.getIdJuego())) {
            throw new IllegalArgumentException("El juego con ID " + dto.getIdJuego() + " no existe.");
        }
        Expansion expansion = new Expansion();
        expansion.setNombre(dto.getNombre().trim());
        expansion.setIdJuego(dto.getIdJuego());
        return convertirADTO(expansionRepository.save(expansion));
    }

    public ExpansionDTO actualizarExpansion(Integer id, ExpansionDTO dto) {
        Expansion existente = expansionRepository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        if (!juegoRepository.existsById(dto.getIdJuego())) {
            throw new IllegalArgumentException("El juego indicado no existe");
        }
        existente.setNombre(dto.getNombre().trim());
        existente.setIdJuego(dto.getIdJuego());
        return convertirADTO(expansionRepository.save(existente));
    }

    public boolean eliminarExpansion(Integer id) {
        if (expansionRepository.existsById(id)) {
            expansionRepository.deleteById(id);
            return true;
        }
        return false;
    }
}