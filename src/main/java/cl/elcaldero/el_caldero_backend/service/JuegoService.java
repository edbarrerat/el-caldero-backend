package cl.elcaldero.el_caldero_backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import cl.elcaldero.el_caldero_backend.model.Juego;
import cl.elcaldero.el_caldero_backend.repository.JuegoRepository;

@Service
public class JuegoService {

    private final JuegoRepository juegoRepository;

    public JuegoService(JuegoRepository juegoRepository) {
        this.juegoRepository = juegoRepository;
    }

    public List<Juego> listarJuegos() {
        return juegoRepository.findAll();
    }

    public Juego guardarJuego(Juego juego) {
        return juegoRepository.save(juego);
    }

    public Juego actualizarJuego(Integer id, Juego juego) {
        Juego existente = juegoRepository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        existente.setNombre(juego.getNombre());
        return juegoRepository.save(existente);
    }

    public boolean eliminarJuego(Integer id) {
        if (juegoRepository.existsById(id)) {
            juegoRepository.deleteById(id);
            return true;
        }
        return false;
    }

    
}