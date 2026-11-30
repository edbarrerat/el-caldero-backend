package cl.elcaldero.el_caldero_backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import cl.elcaldero.el_caldero_backend.model.Marca;
import cl.elcaldero.el_caldero_backend.repository.MarcaRepository;

@Service
public class MarcaService {

    private final MarcaRepository marcaRepository;

    public MarcaService(MarcaRepository marcaRepository) {
        this.marcaRepository = marcaRepository;
    }

    public List<Marca> listarMarcas() {
        return marcaRepository.findAll();
    }

    public Marca guardarMarca(Marca marca) {
        if (marcaRepository.existsByNombreIgnoreCase(marca.getNombre().trim())) {
            throw new IllegalArgumentException("Ya existe una marca con ese nombre");
        }
        return marcaRepository.save(marca);
    }

   public Marca actualizarMarca(Integer id, Marca marca) {
    Marca existente = marcaRepository.findById(id).orElse(null);
    if (existente == null) {
        return null;
    }
    String nombreLimpio = marca.getNombre().trim();
    if (!existente.getNombre().equalsIgnoreCase(nombreLimpio)
            && marcaRepository.existsByNombreIgnoreCase(nombreLimpio)) {
        throw new IllegalArgumentException("Ya existe una marca con ese nombre");
    }
    existente.setNombre(nombreLimpio);
    return marcaRepository.save(existente);
    }

    public boolean eliminarMarca(Integer id) {
        if (marcaRepository.existsById(id)) {
            marcaRepository.deleteById(id);
            return true;
        }
        return false;
    }
}