package com.jcaa.usersmanagement.domain.model.educando;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SolicitudCompraDetalleRecord(
    int nroConsecutivo,
    LocalDate fecha,
    String solicitante,
    String cargoSolicitante,
    String centroCostos,
    String rubroPresupuestal,
    BigDecimal total,
    String estado) {}
