package cl.elcaldero.el_caldero_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.elcaldero.el_caldero_backend.dto.*;
import cl.elcaldero.el_caldero_backend.service.PedidoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<PedidoRespuestaDTO> crearPedido(
            @Valid @RequestBody CrearPedidoDTO solicitud) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pedidoService.crearPedido(solicitud));
    }

    @GetMapping
    public ResponseEntity<List<PedidoRespuestaDTO>> listarPedidos() {

        return ResponseEntity.ok(pedidoService.listarPedidos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoRespuestaDTO> buscarPedido(
            @PathVariable Integer id) {

        return ResponseEntity.ok(pedidoService.buscarPedido(id));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<PedidoRespuestaDTO> actualizarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarEstadoPedidoDTO solicitud) {

        return ResponseEntity.ok(
                pedidoService.actualizarEstado(id, solicitud));
    }
}