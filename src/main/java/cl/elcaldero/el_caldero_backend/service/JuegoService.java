package cl.elcaldero.el_caldero_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import cl.elcaldero.el_caldero_backend.dto.JuegoDTO;
import cl.elcaldero.el_caldero_backend.model.Juego;
import cl.elcaldero.el_caldero_backend.repository.ExpansionRepository;
import cl.elcaldero.el_caldero_backend.repository.JuegoRepository;

@Service
public class JuegoService {

    private final JuegoRepository juegoRepository;
    private final ExpansionRepository expansionRepository;

    public JuegoService(JuegoRepository juegoRepository, ExpansionRepository expansionRepository) {
        this.juegoRepository = juegoRepository;
        this.expansionRepository = expansionRepository;
    }

    private JuegoDTO convertirADTO(Juego juego) {
        JuegoDTO dto = new JuegoDTO();
        dto.setIdJuego(juego.getIdJuego());
        dto.setNombre(juego.getNombre());
        return dto;
    }

    public List<JuegoDTO> listarJuegos() {
        return juegoRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    public JuegoDTO guardarJuego(JuegoDTO dto) {
        String nombreLimpio = dto.getNombre().trim();
        if (juegoRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("El juego ya existe");
        }
        Juego juego = new Juego();
        juego.setNombre(nombreLimpio);
        return convertirADTO(juegoRepository.save(juego));
    }

    public JuegoDTO actualizarJuego(Integer id, JuegoDTO dto) {
        Juego existente = juegoRepository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        String nombreLimpio = dto.getNombre().trim();
        if (!existente.getNombre().equalsIgnoreCase(nombreLimpio)
                && juegoRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("El juego ya existe");
        }
        existente.setNombre(nombreLimpio);
        return convertirADTO(juegoRepository.save(existente));
    }

    public boolean eliminarJuego(Integer id) {
        if (!juegoRepository.existsById(id)) {
            return false;
        }
        if (!expansionRepository.findByIdJuego(id).isEmpty()) {
            throw new IllegalArgumentException("No se puede eliminar el juego porque tiene expansiones asociadas");
        }
        juegoRepository.deleteById(id);
        return true;
    }
}