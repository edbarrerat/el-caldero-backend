package cl.elcaldero.el_caldero_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.elcaldero.el_caldero_backend.dto.*;
import cl.elcaldero.el_caldero_backend.service.PedidoService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;


@Tag(name = "Pedidos", description = "Gestion de pedidos, detalles, stock y estados")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content)
@ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content)
@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @Operation(
        summary = "Crear pedido",
        description = "Permite al cliente registrar un pedido. Valida los productos, cantidades, stock, metodo de pago y envio. Calcula el total y descuenta el stock automaticamente."
    )
    @ApiResponse(responseCode = "201", description = "Pedido registrado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o direccion de envio requerida", content = @Content)
    @ApiResponse(responseCode = "404", description = "Producto o metodo de pago o envio no encontrado", content = @Content)
    @ApiResponse(responseCode = "409", description = "Stock insuficiente o producto inactivo", content = @Content)
    @PostMapping
    public ResponseEntity<PedidoRespuestaDTO> crearPedido(
            @Valid @RequestBody CrearPedidoDTO solicitud) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pedidoService.crearPedido(solicitud));
    }

    @Operation(
        summary = "Listar pedidos",
        description = "El administrador y el vendedor pueden consultar todos los pedidos. El cliente solamente puede consultar los propios."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public ResponseEntity<List<PedidoRespuestaDTO>> listarPedidos() {

        return ResponseEntity.ok(pedidoService.listarPedidos());
    }

    @Operation(
        summary = "Buscar pedido por ID",
        description = "Obtiene un pedido junto con sus detalles. El administrador y el vendedor pueden consultar cualquier pedido. El cliente solamente puede consultar los propios."
    )
    @ApiResponse(responseCode = "200", description = "Pedido encontrado")
    @ApiResponse(responseCode = "404", description = "Pedido no encontrado", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<PedidoRespuestaDTO> buscarPedido(
            @PathVariable Integer id) {

        return ResponseEntity.ok(pedidoService.buscarPedido(id));
    }

    @Operation(
        summary = "Actualizar estado del pedido",
        description = "Permite al administrador modificar el estado de un pedido respetando las transiciones permitidas. La cancelacion devuelve el stock de los productos."
    )
    @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    @ApiResponse(responseCode = "404", description = "Pedido o estado no encontrado", content = @Content)
    @ApiResponse(responseCode = "409", description = "Transicion de estado no permitida o conflicto de stock", content = @Content)
        @PatchMapping("/{id}/estado")
    public ResponseEntity<PedidoRespuestaDTO> actualizarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarEstadoPedidoDTO solicitud) {

        return ResponseEntity.ok(
                pedidoService.actualizarEstado(id, solicitud));
    }
}