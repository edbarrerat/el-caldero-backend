package cl.elcaldero.el_caldero_backend.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import cl.elcaldero.el_caldero_backend.dto.RenovacionTokenDTO;
import cl.elcaldero.el_caldero_backend.dto.LoginUsuarioDTO;
import cl.elcaldero.el_caldero_backend.dto.AutenticacionRespuestaDTO;
import cl.elcaldero.el_caldero_backend.dto.UsuarioRespuestaDTO;
import cl.elcaldero.el_caldero_backend.model.Usuario;
import cl.elcaldero.el_caldero_backend.repository.UsuarioRepository;

@Service
public class AutenticacionService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;
    private final SesionRefreshService sesionRefreshService;

    public AutenticacionService(UsuarioRepository usuarioRepository,
                                PasswordEncoder passwordEncoder,
                                JwtService jwtService,
                                UsuarioService usuarioService,
                                SesionRefreshService sesionRefreshService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.usuarioService = usuarioService;
        this.sesionRefreshService = sesionRefreshService;
    }

    @Transactional
    public AutenticacionRespuestaDTO iniciarSesion(LoginUsuarioDTO dto) {

        Usuario usuario = usuarioRepository.findUsuarioByEmailIgnoreCase(dto.getEmail());

        if (usuario == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"
            );
        }

        if (!passwordEncoder.matches(dto.getPassword(), usuario.getPassword())) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"
            );
        }

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"
            );
        }

        String accessToken = jwtService.generarToken(usuario);
        String refreshToken = sesionRefreshService.crearSesion(usuario.getIdUsuario());

        UsuarioRespuestaDTO usuarioDTO = usuarioService.buscarUsuario(usuario.getIdUsuario());

        AutenticacionRespuestaDTO respuesta = new AutenticacionRespuestaDTO();

        respuesta.setAccessToken(accessToken);
        respuesta.setRefreshToken(refreshToken);
        respuesta.setUsuario(usuarioDTO);

        return respuesta;
    }

    @Transactional
    public AutenticacionRespuestaDTO renovarAutenticacion(RenovacionTokenDTO dto) {
        Integer idUsuario = sesionRefreshService.identificarUsuario(dto.getRefreshToken());

        if (idUsuario == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Refresh Token invalido"
            );
        }

        Usuario usuario = usuarioRepository.findByIdUsuario(idUsuario);

        if (usuario == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Usuario no valido"
            );
        }

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Usuario inactivo"
            );
        }

        String refreshToken = sesionRefreshService.renovarSesion(dto.getRefreshToken());
        String accessToken = jwtService.generarToken(usuario);

        UsuarioRespuestaDTO usuarioDTO = usuarioService.buscarUsuario(usuario.getIdUsuario());

        AutenticacionRespuestaDTO respuesta = new AutenticacionRespuestaDTO();

        respuesta.setAccessToken(accessToken);
        respuesta.setRefreshToken(refreshToken);
        respuesta.setUsuario(usuarioDTO);

        return respuesta;
    }

    public void cerrarSesion(RenovacionTokenDTO dto) {
        sesionRefreshService.revocarSesion(dto.getRefreshToken());
    }
}