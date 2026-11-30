package cl.elcaldero.el_caldero_backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import cl.elcaldero.el_caldero_backend.model.Tipo;
import cl.elcaldero.el_caldero_backend.repository.TipoRepository;

@Service
public class TipoService {

    private final TipoRepository tipoRepository;

    public TipoService(TipoRepository tipoRepository) {
        this.tipoRepository = tipoRepository;
    }

    public List<Tipo> listarTipos() {
        return tipoRepository.findAll();
    }

    public Tipo guardarTipo(Tipo tipo) {
        if (tipoRepository.existsByNombreIgnoreCase(tipo.getNombre().trim())) {
            throw new IllegalArgumentException("Ya existe un tipo con ese nombre");
        }
        return tipoRepository.save(tipo);
    }

    public Tipo actualizarTipo(Integer id, Tipo tipo) {
    Tipo existente = tipoRepository.findById(id).orElse(null);
    if (existente == null) {
        return null;
    }
    String nombreLimpio = tipo.getNombre().trim();
    if (!existente.getNombre().equalsIgnoreCase(nombreLimpio)
            && tipoRepository.existsByNombreIgnoreCase(nombreLimpio)) {
        throw new IllegalArgumentException("Ya existe un tipo con ese nombre");
    }
    existente.setNombre(nombreLimpio);
    return tipoRepository.save(existente);
    }

    public boolean eliminarTipo(Integer id) {
        if (tipoRepository.existsById(id)) {
            tipoRepository.deleteById(id);
            return true;
        }
        return false;
    }
}