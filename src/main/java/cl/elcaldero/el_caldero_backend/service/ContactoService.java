package cl.elcaldero.el_caldero_backend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import cl.elcaldero.el_caldero_backend.dto.CrearContactoDTO;
import cl.elcaldero.el_caldero_backend.dto.ActualizarContactoDTO;
import cl.elcaldero.el_caldero_backend.dto.ContactoRespuestaDTO;
import cl.elcaldero.el_caldero_backend.model.Contacto;
import cl.elcaldero.el_caldero_backend.model.Usuario;
import cl.elcaldero.el_caldero_backend.repository.ContactoRepository;
import cl.elcaldero.el_caldero_backend.repository.UsuarioRepository;

@Service
public class ContactoService {

    private final ContactoRepository contactoRepository;
    private final UsuarioRepository usuarioRepository;

    public ContactoService(ContactoRepository contactoRepository,
                           UsuarioRepository usuarioRepository) {
        this.contactoRepository = contactoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private Usuario obtenerUsuarioAutenticado() {
        Authentication autenticacion = SecurityContextHolder.getContext()
            .getAuthentication();

        if (autenticacion == null || !autenticacion.isAuthenticated()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Usuario no autenticado"
            );
        }

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(
            autenticacion.getName()
        );

        if (usuario == null || !Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Usuario no valido"
            );
        }

        return usuario;
    }

    private boolean tieneRol(String rol) {
        Authentication autenticacion = SecurityContextHolder.getContext()
            .getAuthentication();

        return autenticacion.getAuthorities().stream()
            .anyMatch(autoridad -> autoridad.getAuthority().equals("ROLE_" + rol));
    }

    private void validarPermisos(Usuario usuario, Contacto contacto) {
        if (tieneRol("ADMINISTRADOR")) {
            return;
        }

        if (tieneRol("CLIENTE") &&
            usuario.getIdUsuario().equals(contacto.getIdUsuario())) {
            return;
        }

        throw new ResponseStatusException(
            HttpStatus.FORBIDDEN, "No tiene permisos sobre este contacto"
        );
    }

    private Contacto obtenerContacto(Integer id) {
        Contacto contacto = contactoRepository.findById(id).orElse(null);

        if (contacto == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Contacto no encontrado"
            );
        }

        return contacto;
    }

    private void bloquearUsuario(Integer idUsuario) {
        Usuario usuario = usuarioRepository.findByIdUsuario(idUsuario);

        if (usuario == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Usuario no encontrado"
            );
        }
    }

    private ContactoRespuestaDTO convertirARespuesta(Contacto contacto) {
        ContactoRespuestaDTO dto = new ContactoRespuestaDTO();

        dto.setIdContacto(contacto.getIdContacto());
        dto.setTelefono(contacto.getTelefono());
        dto.setIdUsuario(contacto.getIdUsuario());

        return dto;
    }

    @Transactional(readOnly = true)
    public List<ContactoRespuestaDTO> listarContactos() {
        Usuario usuario = obtenerUsuarioAutenticado();

        List<Contacto> contactos;

        if (tieneRol("ADMINISTRADOR")) {
            contactos = contactoRepository.findAll();
        } else if (tieneRol("CLIENTE")) {
            contactos = contactoRepository.findByIdUsuario(
                usuario.getIdUsuario()
            );
        } else {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "No tiene permisos para listar contactos"
            );
        }

        List<ContactoRespuestaDTO> respuesta = new ArrayList<>();

        for (Contacto contacto : contactos) {
            respuesta.add(convertirARespuesta(contacto));
        }

        return respuesta;
    }

    @Transactional(readOnly = true)
    public ContactoRespuestaDTO buscarContacto(Integer id) {
        Usuario usuario = obtenerUsuarioAutenticado();
        Contacto contacto = obtenerContacto(id);

        validarPermisos(usuario, contacto);

        return convertirARespuesta(contacto);
    }

    @Transactional
    public ContactoRespuestaDTO crearContacto(CrearContactoDTO dto) {
        Usuario usuario = obtenerUsuarioAutenticado();

        Integer idUsuario;

        if (tieneRol("ADMINISTRADOR")) {
            if (dto.getIdUsuario() == null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Debe indicar el usuario del contacto"
                );
            }

            idUsuario = dto.getIdUsuario();

        } else if (tieneRol("CLIENTE")) {
            idUsuario = usuario.getIdUsuario();

            if (dto.getIdUsuario() != null &&
                !idUsuario.equals(dto.getIdUsuario())) {
                throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "No puede registrar contactos para otro usuario"
                );
            }

        } else {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "No tiene permisos para crear contactos"
            );
        }

        bloquearUsuario(idUsuario);

        String telefono = dto.getTelefono().trim();

        if (contactoRepository.existsByIdUsuarioAndTelefono(idUsuario, telefono)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "El telefono ya esta registrado para este usuario"
            );
        }

        Contacto contacto = new Contacto();

        contacto.setTelefono(telefono);
        contacto.setIdUsuario(idUsuario);

        Contacto nuevoContacto = contactoRepository.save(contacto);

        return convertirARespuesta(nuevoContacto);
    }

    @Transactional
    public ContactoRespuestaDTO actualizarContacto(Integer id, ActualizarContactoDTO dto) {
        Usuario usuario = obtenerUsuarioAutenticado();
        Contacto contacto = obtenerContactoConBloqueo(id);

        validarPermisos(usuario, contacto);

        String telefono = dto.getTelefono().trim();

        if (contactoRepository.existsByIdUsuarioAndTelefonoAndIdContactoNot(
                contacto.getIdUsuario(), telefono, id)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "El telefono ya esta registrado para este usuario"
            );
        }

        contacto.setTelefono(telefono);

        Contacto contactoActualizado = contactoRepository.save(contacto);

        return convertirARespuesta(contactoActualizado);
    }

    @Transactional
    public void eliminarContacto(Integer id) {
        Usuario usuario = obtenerUsuarioAutenticado();
        Contacto contacto = obtenerContactoConBloqueo(id);

        validarPermisos(usuario, contacto);

        contactoRepository.delete(contacto);
    }

    private Contacto obtenerContactoConBloqueo(Integer id) {
        Integer idUsuario = contactoRepository.buscarIdUsuarioPorContacto(id);

        if (idUsuario == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Contacto no encontrado"
            );
        }

        bloquearUsuario(idUsuario);

        return obtenerContacto(id);
    }
}