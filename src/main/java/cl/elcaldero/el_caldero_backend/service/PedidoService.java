package cl.elcaldero.el_caldero_backend.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import cl.elcaldero.el_caldero_backend.dto.*;
import cl.elcaldero.el_caldero_backend.model.*;
import cl.elcaldero.el_caldero_backend.repository.*;

import jakarta.persistence.EntityManager;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EstadoRepository estadoRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final MetodoEnvioRepository metodoEnvioRepository;
    private final EntityManager entityManager;
    private final DireccionRepository direccionRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detallePedidoRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository,
            EstadoRepository estadoRepository,
            MetodoPagoRepository metodoPagoRepository,
            MetodoEnvioRepository metodoEnvioRepository,
            DireccionRepository direccionRepository,
            EntityManager entityManager) {

        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.estadoRepository = estadoRepository;
        this.metodoPagoRepository = metodoPagoRepository;
        this.metodoEnvioRepository = metodoEnvioRepository;
        this.direccionRepository = direccionRepository;
        this.entityManager = entityManager;
    }

    private Usuario obtenerUsuarioAutenticado() {

        Authentication autenticacion =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacion == null || !autenticacion.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Usuario no autenticado");
        }

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(
                autenticacion.getName());

        if (usuario == null || !Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Usuario no autorizado");
        }

        return usuario;
    }

    private boolean tieneRol(String rol) {

        Authentication autenticacion =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacion != null) {
            return autenticacion.getAuthorities().stream()
                    .anyMatch(autoridad ->
                            autoridad.getAuthority().equals("ROLE_" + rol));
        }

        return false;
    }

    private DetallePedidoRespuestaDTO convertirDetalle(
            DetallePedido detalle) {

        DetallePedidoRespuestaDTO respuesta =
                new DetallePedidoRespuestaDTO();

        Producto producto = productoRepository.findById(
                detalle.getIdProducto()).orElse(null);

        respuesta.setIdDetalle(detalle.getIdDetalle());
        respuesta.setIdProducto(detalle.getIdProducto());

        if (producto != null) {
            respuesta.setNombreProducto(producto.getNombre());
        }

        respuesta.setCantidad(detalle.getCantidad());
        respuesta.setPrecioUnitario(detalle.getPrecioUnitario());

        return respuesta;
    }

    private PedidoRespuestaDTO convertirPedido(Pedido pedido) {

        PedidoRespuestaDTO respuesta = new PedidoRespuestaDTO();

        Usuario cliente = usuarioRepository.findById(
                pedido.getIdUsuario()).orElse(null);

        Estado estado = estadoRepository.findById(
                pedido.getIdEstado()).orElse(null);

        respuesta.setIdPedido(pedido.getIdPedido());
        respuesta.setFecha(pedido.getFecha());
        respuesta.setTotal(pedido.getTotal());
        respuesta.setIdUsuario(pedido.getIdUsuario());

        if (cliente != null) {
            respuesta.setNombreCliente(cliente.getNombre());
        }

        respuesta.setIdEstado(pedido.getIdEstado());

        if (estado != null) {
            respuesta.setNombreEstado(estado.getNombre());
        }

        respuesta.setIdMetodoPago(pedido.getIdMetodoPago());
        respuesta.setIdMetodoEnvio(pedido.getIdMetodoEnvio());
        respuesta.setIdDireccionEnvio(pedido.getIdDireccionEnvio());

        List<DetallePedidoRespuestaDTO> detalles = new ArrayList<>();

        for (DetallePedido detalle :
                detallePedidoRepository.findByIdPedido(
                        pedido.getIdPedido())) {

            detalles.add(convertirDetalle(detalle));
        }

        respuesta.setDetalles(detalles);

        return respuesta;
    }

    @Transactional
    public PedidoRespuestaDTO crearPedido(CrearPedidoDTO solicitud) {

        Usuario usuario = obtenerUsuarioAutenticado();

        if (!tieneRol("CLIENTE")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo los clientes pueden crear pedidos");
        }

        usuario = usuarioRepository.findByIdUsuario(usuario.getIdUsuario());

        if (usuario == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Usuario no autorizado");
        }

        entityManager.refresh(usuario, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Usuario no autorizado");
        }

        if (!Integer.valueOf(2).equals(usuario.getIdRol())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo los clientes pueden crear pedidos");
        }

        if (solicitud.getDetalles() == null
                || solicitud.getDetalles().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El pedido debe contener productos");
        }

        if (!metodoPagoRepository.existsById(
                solicitud.getIdMetodoPago())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Metodo de pago no encontrado");
        }

        if (!metodoEnvioRepository.existsById(
                solicitud.getIdMetodoEnvio())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Metodo de envio no encontrado");
        }

        Integer idDireccionEnvio = null;

        if (solicitud.getIdMetodoEnvio().equals(1)) {

            if (solicitud.getIdDireccionEnvio() == null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El despacho requiere una direccion registrada");
            }

            Direccion direccion = direccionRepository.findById(
                    solicitud.getIdDireccionEnvio()).orElse(null);

            if (direccion == null) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Direccion no encontrada");
            }

            if (!usuario.getIdUsuario().equals(direccion.getIdUsuario())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "La direccion no corresponde al usuario");
            }

            if (!Boolean.TRUE.equals(direccion.getActivo())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "La direccion no se encuentra activa");
            }

            if (!direccion.getIdDireccion().equals(usuario.getIdDireccion())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "La direccion no corresponde a la direccion actual");
            }

            idDireccionEnvio = direccion.getIdDireccion();

        } else if (!solicitud.getIdMetodoEnvio().equals(2)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Metodo de envio no admitido");
        }

        if (!estadoRepository.existsById(1)) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Estado inicial no disponible");
        }
        Set<Integer> productosRegistrados = new HashSet<>();

        for (CrearDetallePedidoDTO detalle : solicitud.getDetalles()) {

            if (detalle.getCantidad() == null
                    || detalle.getCantidad() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La cantidad debe ser mayor que cero");
            }

            if (!productosRegistrados.add(detalle.getIdProducto())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El pedido contiene productos duplicados");
            }
        }

        List<CrearDetallePedidoDTO> detallesSolicitud =
                new ArrayList<>(solicitud.getDetalles());

        detallesSolicitud.sort(
                Comparator.comparing(CrearDetallePedidoDTO::getIdProducto));

        BigDecimal total = BigDecimal.ZERO;

        List<DetallePedido> detallesPedido = new ArrayList<>();

        for (CrearDetallePedidoDTO detalleSolicitud : detallesSolicitud) {

            Producto producto = productoRepository.findByIdProducto(
                    detalleSolicitud.getIdProducto());

            if (producto == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado");
            }

            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El producto no se encuentra activo");
            }

            if (producto.getStock() < detalleSolicitud.getCantidad()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuficiente para " + producto.getNombre());
            }

            DetallePedido detalle = new DetallePedido();

            detalle.setIdProducto(producto.getIdProducto());
            detalle.setCantidad(detalleSolicitud.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());

            BigDecimal subtotal = producto.getPrecio().multiply(
                    BigDecimal.valueOf(detalleSolicitud.getCantidad()));

            total = total.add(subtotal);

            producto.setStock(
                    producto.getStock() - detalleSolicitud.getCantidad());

            productoRepository.save(producto);

            detallesPedido.add(detalle);
        }

        Pedido pedido = new Pedido();

        pedido.setIdUsuario(usuario.getIdUsuario());
        pedido.setIdEstado(1);
        pedido.setIdMetodoPago(solicitud.getIdMetodoPago());
        pedido.setIdMetodoEnvio(solicitud.getIdMetodoEnvio());
        pedido.setIdDireccionEnvio(idDireccionEnvio);
        pedido.setTotal(total);

        Pedido pedidoGuardado = pedidoRepository.saveAndFlush(pedido);

        entityManager.refresh(pedidoGuardado);

        for (DetallePedido detalle : detallesPedido) {

            detalle.setIdPedido(pedidoGuardado.getIdPedido());

            detallePedidoRepository.save(detalle);
        }

        return convertirPedido(pedidoGuardado);
    }

    @Transactional(readOnly = true)
    public List<PedidoRespuestaDTO> listarPedidos() {

        Usuario usuario = obtenerUsuarioAutenticado();

        List<Pedido> pedidos;

        if (tieneRol("ADMINISTRADOR") || tieneRol("VENDEDOR")) {

            pedidos = pedidoRepository.findAllByOrderByFechaDesc();

        } else if (tieneRol("CLIENTE")) {

            pedidos = pedidoRepository.findByIdUsuarioOrderByFechaDesc(
                    usuario.getIdUsuario());

        } else {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Rol no autorizado");
        }

        List<PedidoRespuestaDTO> respuesta = new ArrayList<>();

        for (Pedido pedido : pedidos) {
            respuesta.add(convertirPedido(pedido));
        }

        return respuesta;
    }

    @Transactional(readOnly = true)
    public PedidoRespuestaDTO buscarPedido(Integer idPedido) {

        Usuario usuario = obtenerUsuarioAutenticado();

        Pedido pedido = pedidoRepository.findById(idPedido).orElse(null);

        if (pedido == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Pedido no encontrado");
        }

        if (tieneRol("CLIENTE")) {

            if (!pedido.getIdUsuario().equals(usuario.getIdUsuario())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "No puedes consultar pedidos de otros usuarios");
            }

        } else if (!tieneRol("ADMINISTRADOR")
                && !tieneRol("VENDEDOR")) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Rol no autorizado");
        }

        return convertirPedido(pedido);
    }

    private boolean transicionValida(
            Integer estadoActual, Integer estadoNuevo) {

        if (estadoActual.equals(1)) {
            return estadoNuevo.equals(2) || estadoNuevo.equals(6);
        }

        if (estadoActual.equals(2)) {
            return estadoNuevo.equals(3) || estadoNuevo.equals(6);
        }

        if (estadoActual.equals(3)) {
            return estadoNuevo.equals(4) || estadoNuevo.equals(6);
        }

        if (estadoActual.equals(4)) {
            return estadoNuevo.equals(5);
        }

        return false;
    }

    private void devolverStock(Integer idPedido) {

        List<DetallePedido> detalles = new ArrayList<>(
                detallePedidoRepository.findByIdPedido(idPedido));

        detalles.sort(
                Comparator.comparing(DetallePedido::getIdProducto));

        for (DetallePedido detalle : detalles) {

            Producto producto = productoRepository.findByIdProducto(
                    detalle.getIdProducto());

            if (producto == null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No se pudo recuperar el producto del pedido");
            }

            producto.setStock(
                    producto.getStock() + detalle.getCantidad());

            productoRepository.save(producto);
        }
    }

    @Transactional
    public PedidoRespuestaDTO actualizarEstado(
            Integer idPedido, ActualizarEstadoPedidoDTO solicitud) {

        obtenerUsuarioAutenticado();

        if (!tieneRol("ADMINISTRADOR")) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo el administrador puede actualizar pedidos");
        }

        Pedido pedido = pedidoRepository.findByIdPedido(idPedido);

        if (pedido == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Pedido no encontrado");
        }

        Integer estadoNuevo = solicitud.getIdEstado();

        if (!estadoRepository.existsById(estadoNuevo)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Estado no encontrado");
        }

        if (!transicionValida(pedido.getIdEstado(), estadoNuevo)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Transicion de estado no permitida");
        }

        if (estadoNuevo.equals(6)) {
            devolverStock(pedido.getIdPedido());
        }

        pedido.setIdEstado(estadoNuevo);

        Pedido pedidoActualizado = pedidoRepository.save(pedido);

        return convertirPedido(pedidoActualizado);
    }
}