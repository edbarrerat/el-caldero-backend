package cl.elcaldero.el_caldero_backend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import cl.elcaldero.el_caldero_backend.dto.ActualizarUsuarioDTO;
import cl.elcaldero.el_caldero_backend.dto.ActualizarRolUsuarioDTO;
import cl.elcaldero.el_caldero_backend.dto.ActualizarEstadoUsuarioDTO;
import cl.elcaldero.el_caldero_backend.dto.RegistroUsuarioDTO;
import cl.elcaldero.el_caldero_backend.dto.UsuarioRespuestaDTO;
import cl.elcaldero.el_caldero_backend.model.Usuario;
import cl.elcaldero.el_caldero_backend.repository.UsuarioRepository;
import cl.elcaldero.el_caldero_backend.model.Rol;
import cl.elcaldero.el_caldero_backend.repository.RolRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final SesionRefreshService sesionRefreshService;

    public UsuarioService(UsuarioRepository usuarioRepository,
                        RolRepository rolRepository,
                        PasswordEncoder passwordEncoder,
                        SesionRefreshService sesionRefreshService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.sesionRefreshService = sesionRefreshService;
    }

    public List<UsuarioRespuestaDTO> listarUsuarios() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        List<UsuarioRespuestaDTO> usuariosDTO = new ArrayList<>();

        for (Usuario usuario : usuarios) {
            usuariosDTO.add(convertirARespuesta(usuario));
        }

        return usuariosDTO;
    }

    public UsuarioRespuestaDTO buscarUsuario(Integer id) {
        Usuario usuario = usuarioRepository.findById(id).orElse(null);

        if (usuario == null) {
            return null;
        }

        return convertirARespuesta(usuario);
    }

    
    public UsuarioRespuestaDTO registrarUsuario(RegistroUsuarioDTO dto) {
        if (usuarioRepository.existsByEmailIgnoreCase(dto.getEmail())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El correo electronico ya esta registrado"
            );
        }
        
        Rol rolCliente = rolRepository.findByNombre("CLIENTE");

        if (rolCliente == null) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No se encontro el rol CLIENTE"
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNombre(dto.getNombre());
        usuario.setEmail(dto.getEmail());
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        usuario.setActivo(true);
        usuario.setIdRol(rolCliente.getIdRol());

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        return convertirARespuesta(usuarioGuardado);
    }


    private UsuarioRespuestaDTO convertirARespuesta(Usuario usuario) {
        UsuarioRespuestaDTO dto = new UsuarioRespuestaDTO();

        dto.setIdUsuario(usuario.getIdUsuario());
        dto.setNombre(usuario.getNombre());
        dto.setEmail(usuario.getEmail());
        dto.setActivo(usuario.getActivo());
        dto.setFechaRegistro(usuario.getFechaRegistro());
        dto.setIdRol(usuario.getIdRol());
        dto.setIdDireccion(usuario.getIdDireccion());

        return dto;
    }

    private Usuario buscarUsuarioConBloqueo(Integer id) {
        Usuario usuario = usuarioRepository.findByIdUsuario(id);

        if (usuario == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            );
        }

        return usuario;
    }

    private void validarCuentaPropia(Usuario usuario) {
        String emailAutenticado = SecurityContextHolder.getContext()
            .getAuthentication().getName();

        if (usuario.getEmail().equalsIgnoreCase(emailAutenticado)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No puede realizar esta operacion sobre su propia cuenta"
            );
        }
    }

    @Transactional
    public UsuarioRespuestaDTO actualizarUsuario(Integer id, ActualizarUsuarioDTO dto) {
        Usuario usuario = buscarUsuarioConBloqueo(id);

        if (usuarioRepository.existsByEmailIgnoreCaseAndIdUsuarioNot(dto.getEmail(), id)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El correo electronico ya esta registrado"
            );
        }

        usuario.setNombre(dto.getNombre());
        usuario.setEmail(dto.getEmail());

        Usuario usuarioActualizado = usuarioRepository.save(usuario);

        return convertirARespuesta(usuarioActualizado);
    }

    @Transactional
    public UsuarioRespuestaDTO actualizarRolUsuario(Integer id, ActualizarRolUsuarioDTO dto) {
        Usuario usuario = buscarUsuarioConBloqueo(id);

        validarCuentaPropia(usuario);

        Rol rol = rolRepository.findById(dto.getIdRol()).orElse(null);

        if (rol == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Rol no encontrado"
            );
        }

        usuario.setIdRol(rol.getIdRol());

        Usuario usuarioActualizado = usuarioRepository.save(usuario);

        return convertirARespuesta(usuarioActualizado);
    }

    @Transactional
    public UsuarioRespuestaDTO actualizarEstadoUsuario(Integer id, ActualizarEstadoUsuarioDTO dto) {
        Usuario usuario = buscarUsuarioConBloqueo(id);

        validarCuentaPropia(usuario);

        usuario.setActivo(dto.getActivo());

        Usuario usuarioActualizado = usuarioRepository.save(usuario);

        if (!Boolean.TRUE.equals(dto.getActivo())) {
            sesionRefreshService.revocarSesionesUsuario(id);
        }

        return convertirARespuesta(usuarioActualizado);
    }
}
