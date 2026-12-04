package com.jcaa.usersmanagement.domain.model.educando;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OrdenCompraDetalleRecord(
    int nroOrden,
    LocalDate fechaOrden,
    String nitProveedor,
    String nombreProveedor,
    int nroSolicitud,
    BigDecimal montoTotal,
    String estado,
    String aprobador) {}
