package com.casopractico.caso02.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemCarrito implements Serializable {
    private static final long serialVersionUID = 1L;

    private Postre postre;

    private int cantidad;

    private BigDecimal precioHistorico;

    public BigDecimal getMontoLinea() {
        BigDecimal precio = precioHistorico != null ? precioHistorico : postre.getPrecio();
        return precio.multiply(BigDecimal.valueOf(cantidad));
    }
}
