package cl.elcaldero.el_caldero_backend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import cl.elcaldero.el_caldero_backend.dto.ActualizarDireccionDTO;
import cl.elcaldero.el_caldero_backend.dto.CrearDireccionDTO;
import cl.elcaldero.el_caldero_backend.dto.DireccionRespuestaDTO;
import cl.elcaldero.el_caldero_backend.model.Direccion;
import cl.elcaldero.el_caldero_backend.model.Usuario;
import cl.elcaldero.el_caldero_backend.repository.ComunaRepository;
import cl.elcaldero.el_caldero_backend.repository.DireccionRepository;
import cl.elcaldero.el_caldero_backend.repository.PedidoRepository;
import cl.elcaldero.el_caldero_backend.repository.UsuarioRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

@Service
public class DireccionService {

    private final DireccionRepository direccionRepository;
    private final ComunaRepository comunaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;
    private final EntityManager entityManager;

    public DireccionService(DireccionRepository direccionRepository,
                        ComunaRepository comunaRepository,
                        UsuarioRepository usuarioRepository,
                        PedidoRepository pedidoRepository,
                        EntityManager entityManager) {
    this.direccionRepository = direccionRepository;
    this.comunaRepository = comunaRepository;
    this.usuarioRepository = usuarioRepository;
    this.pedidoRepository = pedidoRepository;
    this.entityManager = entityManager;
}

    private Usuario obtenerUsuarioAutenticado() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();

        if (autenticacion == null || !autenticacion.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no autenticado");
        }

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(autenticacion.getName());

        if (usuario == null || !Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no valido");
        }

        return usuario;
    }

    private boolean tieneRol(String rol) {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        return autenticacion.getAuthorities().stream()
                .anyMatch(autoridad -> autoridad.getAuthority().equals("ROLE_" + rol));
    }

    private void validarPermisos(Usuario usuario, Direccion direccion) {
        if (tieneRol("ADMINISTRADOR")) {
            return;
        }
        if (tieneRol("CLIENTE") && usuario.getIdUsuario().equals(direccion.getIdUsuario())) {
            return;
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tiene permisos sobre esta direccion");
    }

    private Direccion obtenerDireccionActiva(Integer id) {
        Direccion direccion = direccionRepository.findById(id).orElse(null);
        if (direccion == null || !Boolean.TRUE.equals(direccion.getActivo())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Direccion no encontrada");
        }
        return direccion;
    }

    private DireccionRespuestaDTO convertirARespuesta(Direccion direccion) {
        DireccionRespuestaDTO dto = new DireccionRespuestaDTO();
        dto.setIdDireccion(direccion.getIdDireccion());
        dto.setCalle(direccion.getCalle());
        dto.setNumero(direccion.getNumero());
        dto.setDepartamento(direccion.getDepartamento());
        dto.setReferencia(direccion.getReferencia());
        dto.setIdComuna(direccion.getIdComuna());
        dto.setIdUsuario(direccion.getIdUsuario());
        dto.setActivo(direccion.getActivo());
        return dto;
    }

    @Transactional(readOnly = true)
    public List<DireccionRespuestaDTO> listarDirecciones() {
        Usuario usuario = obtenerUsuarioAutenticado();
        List<Direccion> direcciones;

        if (tieneRol("ADMINISTRADOR")) {
            direcciones = direccionRepository.findByActivoTrue();
        } else if (tieneRol("CLIENTE")) {
            direcciones = direccionRepository.findByIdUsuarioAndActivoTrue(usuario.getIdUsuario());
        } else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tiene permisos para listar direcciones");
        }

        List<DireccionRespuestaDTO> respuesta = new ArrayList<>();
        for (Direccion d : direcciones) {
            respuesta.add(convertirARespuesta(d));
        }
        return respuesta;
    }

    @Transactional(readOnly = true)
    public DireccionRespuestaDTO buscarDireccion(Integer id) {
        Usuario usuario = obtenerUsuarioAutenticado();
        Direccion direccion = obtenerDireccionActiva(id);
        validarPermisos(usuario, direccion);
        return convertirARespuesta(direccion);
    }

    private Usuario bloquearUsuario(Integer idUsuario) {
        Usuario usuario = usuarioRepository.findByIdUsuario(idUsuario);

        if (usuario == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }

        entityManager.refresh(usuario, LockModeType.PESSIMISTIC_WRITE);

        return usuario;
    }

    private void desactivarDirecciones(Integer idUsuario) {

        List<Direccion> direcciones =
                direccionRepository.findByIdUsuarioAndActivoTrue(idUsuario);

        for (Direccion direccion : direcciones) {

            direccion.setActivo(false);
            direccionRepository.save(direccion);
        }
    }

    private void asociarDireccion(Usuario usuario, Direccion direccion) {

        usuario.setIdDireccion(direccion.getIdDireccion());
        usuarioRepository.save(usuario);
    }

    @Transactional
    public DireccionRespuestaDTO crearDireccion(CrearDireccionDTO dto) {

        Usuario usuario = obtenerUsuarioAutenticado();

        Integer idUsuarioDestino;

        if (tieneRol("ADMINISTRADOR")) {

            if (dto.getIdUsuario() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Debe indicar el usuario de la direccion");
            }

            idUsuarioDestino = dto.getIdUsuario();

        } else if (tieneRol("CLIENTE")) {

            idUsuarioDestino = usuario.getIdUsuario();

            if (dto.getIdUsuario() != null
                    && !idUsuarioDestino.equals(dto.getIdUsuario())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "No puede registrar direcciones para otro usuario");
            }

        } else {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tiene permisos para crear direcciones");
        }

        Usuario usuarioDestino = bloquearUsuario(idUsuarioDestino);

        if (!comunaRepository.existsById(dto.getIdComuna())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La comuna indicada no existe");
        }

        desactivarDirecciones(idUsuarioDestino);

        Direccion direccion = new Direccion();

        direccion.setCalle(dto.getCalle().trim());
        direccion.setNumero(dto.getNumero().trim());
        direccion.setDepartamento(dto.getDepartamento() != null
                ? dto.getDepartamento().trim() : null);
        direccion.setReferencia(dto.getReferencia() != null
                ? dto.getReferencia().trim() : null);
        direccion.setIdComuna(dto.getIdComuna());
        direccion.setIdUsuario(idUsuarioDestino);
        direccion.setActivo(true);

        Direccion guardada = direccionRepository.save(direccion);

        asociarDireccion(usuarioDestino, guardada);

        return convertirARespuesta(guardada);
    }

    @Transactional
    public DireccionRespuestaDTO actualizarDireccion(
            Integer id, ActualizarDireccionDTO dto) {

        Usuario usuario = obtenerUsuarioAutenticado();

        Integer idUsuarioDestino =
                direccionRepository.buscarIdUsuarioPorDireccion(id);

        if (idUsuarioDestino == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Direccion no encontrada");
        }

        Usuario usuarioDestino = bloquearUsuario(idUsuarioDestino);

        Direccion existente = obtenerDireccionActiva(id);

        validarPermisos(usuario, existente);

        if (!comunaRepository.existsById(dto.getIdComuna())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La comuna indicada no existe");
        }

        Direccion direccion;

        if (pedidoRepository.existsByIdDireccionEnvio(id)) {

            existente.setActivo(false);
            direccionRepository.save(existente);

            direccion = new Direccion();
            direccion.setIdUsuario(existente.getIdUsuario());
            direccion.setActivo(true);

        } else {

            direccion = existente;
        }

        direccion.setCalle(dto.getCalle().trim());
        direccion.setNumero(dto.getNumero().trim());
        direccion.setDepartamento(dto.getDepartamento() != null
                ? dto.getDepartamento().trim() : null);
        direccion.setReferencia(dto.getReferencia() != null
                ? dto.getReferencia().trim() : null);
        direccion.setIdComuna(dto.getIdComuna());

        Direccion guardada = direccionRepository.save(direccion);

        asociarDireccion(usuarioDestino, guardada);

        return convertirARespuesta(guardada);
    }

    @Transactional
    public void eliminarDireccion(Integer id) {
        Usuario usuario = obtenerUsuarioAutenticado();

        Integer idUsuarioDestino =
                direccionRepository.buscarIdUsuarioPorDireccion(id);

        if (idUsuarioDestino == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Direccion no encontrada");
        }

        Usuario usuarioDestino = bloquearUsuario(idUsuarioDestino);

        Direccion existente = obtenerDireccionActiva(id);

        validarPermisos(usuario, existente);

        if (id.equals(usuarioDestino.getIdDireccion())) {

            usuarioDestino.setIdDireccion(null);
            usuarioRepository.saveAndFlush(usuarioDestino);
        }

        if (pedidoRepository.existsByIdDireccionEnvio(id)) {

            existente.setActivo(false);
            direccionRepository.save(existente);

        } else {

            direccionRepository.delete(existente);
        }
    }
}