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

@Service
public class DireccionService {

    private final DireccionRepository direccionRepository;
    private final ComunaRepository comunaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;

    public DireccionService(DireccionRepository direccionRepository,
                            ComunaRepository comunaRepository,
                            UsuarioRepository usuarioRepository,
                            PedidoRepository pedidoRepository) {
        this.direccionRepository = direccionRepository;
        this.comunaRepository = comunaRepository;
        this.usuarioRepository = usuarioRepository;
        this.pedidoRepository = pedidoRepository;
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

    @Transactional
    public DireccionRespuestaDTO crearDireccion(CrearDireccionDTO dto) {
        Usuario usuario = obtenerUsuarioAutenticado();
        Integer idUsuarioDestino;

        if (tieneRol("ADMINISTRADOR")) {
            if (dto.getIdUsuario() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar el usuario de la direccion");
            }
            idUsuarioDestino = dto.getIdUsuario();
        } else if (tieneRol("CLIENTE")) {
            idUsuarioDestino = usuario.getIdUsuario();
            if (dto.getIdUsuario() != null && !idUsuarioDestino.equals(dto.getIdUsuario())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puede registrar direcciones para otro usuario");
            }
        } else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tiene permisos para crear direcciones");
        }

        if (usuarioRepository.findByIdUsuario(idUsuarioDestino) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }

        if (!comunaRepository.existsById(dto.getIdComuna())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La comuna indicada no existe");
        }

        Direccion direccion = new Direccion();
        direccion.setCalle(dto.getCalle().trim());
        direccion.setNumero(dto.getNumero().trim());
        direccion.setDepartamento(dto.getDepartamento() != null ? dto.getDepartamento().trim() : null);
        direccion.setReferencia(dto.getReferencia() != null ? dto.getReferencia().trim() : null);
        direccion.setIdComuna(dto.getIdComuna());
        direccion.setIdUsuario(idUsuarioDestino);
        direccion.setActivo(true);

        return convertirARespuesta(direccionRepository.save(direccion));
    }

    @Transactional
    public DireccionRespuestaDTO actualizarDireccion(Integer id, ActualizarDireccionDTO dto) {
        Usuario usuario = obtenerUsuarioAutenticado();
        Direccion existente = obtenerDireccionActiva(id);
        validarPermisos(usuario, existente);

        if (!comunaRepository.existsById(dto.getIdComuna())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La comuna indicada no existe");
        }

        // Punto 5: Si la direccion ya fue usada en un pedido, se conserva inactiva y se crea una nueva. Así no la eliminamos y la almacenamos para mantener el historial de pedidos con su direccion respectiva de despacho.
        if (pedidoRepository.existsByIdDireccionEnvio(id)) {
            existente.setActivo(false);
            direccionRepository.save(existente);

            Direccion nueva = new Direccion();
            nueva.setCalle(dto.getCalle().trim());
            nueva.setNumero(dto.getNumero().trim());
            nueva.setDepartamento(dto.getDepartamento() != null ? dto.getDepartamento().trim() : null);
            nueva.setReferencia(dto.getReferencia() != null ? dto.getReferencia().trim() : null);
            nueva.setIdComuna(dto.getIdComuna());
            nueva.setIdUsuario(existente.getIdUsuario());
            nueva.setActivo(true);

            return convertirARespuesta(direccionRepository.save(nueva));
        }

        // Si nunca se uso en un pedido, se actualiza directamente
        existente.setCalle(dto.getCalle().trim());
        existente.setNumero(dto.getNumero().trim());
        existente.setDepartamento(dto.getDepartamento() != null ? dto.getDepartamento().trim() : null);
        existente.setReferencia(dto.getReferencia() != null ? dto.getReferencia().trim() : null);
        existente.setIdComuna(dto.getIdComuna());

        return convertirARespuesta(direccionRepository.save(existente));
    }

    @Transactional
    public void eliminarDireccion(Integer id) {
        Usuario usuario = obtenerUsuarioAutenticado();
        Direccion existente = obtenerDireccionActiva(id);
        validarPermisos(usuario, existente);

        // validamos si la direccion fue usada en pedidos anteriores, sí lo fue, se desactiva, en caso contrario se elimina. Esto se hace para mantener el historial de pedidos con su dirección respectiva de despacho.
        if (pedidoRepository.existsByIdDireccionEnvio(id)) {
            existente.setActivo(false);
            direccionRepository.save(existente);
        } else {
            direccionRepository.delete(existente);
        }
    }
}