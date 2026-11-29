package cl.elcaldero.el_caldero_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import cl.elcaldero.el_caldero_backend.model.Direccion;
import cl.elcaldero.el_caldero_backend.repository.ComunaRepository;
import cl.elcaldero.el_caldero_backend.repository.DireccionRepository;

@Service 
public class DireccionService {

    private final DireccionRepository direccionRepository;
    private final ComunaRepository comunaRepository;

    public DireccionService(DireccionRepository direccionRepository, ComunaRepository comunaRepository) {
        this.direccionRepository = direccionRepository;
        this.comunaRepository = comunaRepository;
    }

    public List<Direccion> listarDirecciones() {
        return direccionRepository.findAll();
    }

    public List<Direccion> listarDireccionesPorComuna(Integer idComuna) {
        return direccionRepository.findByIdComuna(idComuna);
    }

    public Direccion guardarDireccion(Direccion direccion) {
        if (!comunaRepository.existsById(direccion.getIdComuna())) {
            throw new IllegalArgumentException("La comuna con ID " + direccion.getIdComuna() + " no existe.");
        }
        return direccionRepository.save(direccion);
    }

    public Direccion actualizarDireccion(Integer id, Direccion direccion) {
        Direccion existente = direccionRepository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        if (!comunaRepository.existsById(direccion.getIdComuna())) {
            throw new IllegalArgumentException("La comuna con ID " + direccion.getIdComuna() + " no existe.");
        }
        existente.setCalle(direccion.getCalle());
        existente.setNumero(direccion.getNumero());
        existente.setDepartamento(direccion.getDepartamento());
        existente.setReferencia(direccion.getReferencia());
        existente.setIdComuna(direccion.getIdComuna());
        return direccionRepository.save(existente);
    }

    public boolean eliminarDireccion(Integer id) {
        if (direccionRepository.existsById(id)) {
            direccionRepository.deleteById(id);
            return true;
        }
        return false;
    }

    

}
