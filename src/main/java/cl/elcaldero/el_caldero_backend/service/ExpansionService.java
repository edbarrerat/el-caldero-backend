package cl.elcaldero.el_caldero_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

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

    public List<Expansion> listarExpansiones() {
        return expansionRepository.findAll();
    }

    public List<Expansion> listarExpansionesPorJuego(Integer idJuego) {
        return expansionRepository.findByIdJuego(idJuego);
    }

    public Expansion guardarExpansion(Expansion expansion) {
        if (!juegoRepository.existsById(expansion.getIdJuego())) {
            throw new IllegalArgumentException("El juego con ID " + expansion.getIdJuego() + " no existe.");
        }
        return expansionRepository.save(expansion);
    }

    public Expansion actualizarExpansion(Integer id, Expansion expansion) {
        Expansion existente = expansionRepository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        if (!juegoRepository.existsById(expansion.getIdJuego())) {
            throw new IllegalArgumentException("El juego indicado no existe");
        }
        existente.setNombre(expansion.getNombre());
        existente.setIdJuego(expansion.getIdJuego());
        return expansionRepository.save(existente);
    }

    public boolean eliminarExpansion(Integer id) {
        if (expansionRepository.existsById(id)) {
            expansionRepository.deleteById(id);
            return true;
        }
        return false;
    }

    

}