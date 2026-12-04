package com.casopractico.caso02.domain;

import java.math.BigDecimal;


public interface ReporteVentaPostre {

    String getNombre();

    Long getUnidadesVendidas();

    BigDecimal getMontoTotal();
}
