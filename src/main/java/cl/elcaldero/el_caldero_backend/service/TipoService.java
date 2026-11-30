package cl.elcaldero.el_caldero_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import cl.elcaldero.el_caldero_backend.dto.TipoDTO;
import cl.elcaldero.el_caldero_backend.model.Tipo;
import cl.elcaldero.el_caldero_backend.repository.TipoRepository;

@Service
public class TipoService {

    private final TipoRepository tipoRepository;

    public TipoService(TipoRepository tipoRepository) {
        this.tipoRepository = tipoRepository;
    }

    private TipoDTO convertirADTO(Tipo tipo) {
        TipoDTO dto = new TipoDTO();
        dto.setIdTipo(tipo.getIdTipo());
        dto.setNombre(tipo.getNombre());
        return dto;
    }

    public List<TipoDTO> listarTipos() {
        return tipoRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    public TipoDTO guardarTipo(TipoDTO dto) {
        String nombreLimpio = dto.getNombre().trim();
        if (tipoRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("Ya existe un tipo con ese nombre");
        }
        Tipo tipo = new Tipo();
        tipo.setNombre(nombreLimpio);
        return convertirADTO(tipoRepository.save(tipo));
    }

    public TipoDTO actualizarTipo(Integer id, TipoDTO dto) {
        Tipo existente = tipoRepository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        String nombreLimpio = dto.getNombre().trim();
        if (!existente.getNombre().equalsIgnoreCase(nombreLimpio)
                && tipoRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("Ya existe un tipo con ese nombre");
        }
        existente.setNombre(nombreLimpio);
        return convertirADTO(tipoRepository.save(existente));
    }

    public boolean eliminarTipo(Integer id) {
        if (tipoRepository.existsById(id)) {
            tipoRepository.deleteById(id);
            return true;
        }
        return false;
    }
}