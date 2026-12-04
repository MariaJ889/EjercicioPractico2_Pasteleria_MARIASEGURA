package com.casopractico.caso02.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "detalle_pedido")
@NoArgsConstructor
@AllArgsConstructor
public class DetallePedido implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Integer idDetalle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pedido")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_postre")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Postre postre;

    @Column(name = "precio_historico")
    private BigDecimal precioHistorico;
    private int cantidad;

    //Subtotal de la linea (precio historico x cantidad)
    public BigDecimal getMontoLinea() {
        return precioHistorico.multiply(BigDecimal.valueOf(cantidad));
    }
}
