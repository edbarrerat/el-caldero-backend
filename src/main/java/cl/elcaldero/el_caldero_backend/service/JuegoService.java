package cl.elcaldero.el_caldero_backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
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

    public List<Juego> listarJuegos() {
        return juegoRepository.findAll();
    }

    public Juego guardarJuego(Juego juego) {
        String nombreLimpio = juego.getNombre().trim();
        if (juegoRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("El juego ya existe");
        }
        juego.setNombre(nombreLimpio);
        return juegoRepository.save(juego);
    }

    public Juego actualizarJuego(Integer id, Juego juego) {
        Juego existente = juegoRepository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        String nombreLimpio = juego.getNombre().trim();
        if (!existente.getNombre().equalsIgnoreCase(nombreLimpio)
                && juegoRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("El juego ya existe");
        }
        existente.setNombre(nombreLimpio);
        return juegoRepository.save(existente);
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