package cl.elcaldero.el_caldero_backend.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPedido;

    @Column(insertable = false, updatable = false)
    private OffsetDateTime fecha;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal total = BigDecimal.ZERO;

    @NotNull
    private Integer idUsuario;

    @NotNull
    private Integer idEstado;

    @NotNull
    private Integer idMetodoPago;

    @NotNull
    private Integer idMetodoEnvio;

    private Integer idDireccionEnvio;
}