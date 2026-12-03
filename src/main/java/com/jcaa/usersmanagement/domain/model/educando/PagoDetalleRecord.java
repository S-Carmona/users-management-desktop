package com.jcaa.usersmanagement.domain.model.educando;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoDetalleRecord(
    String pagoId,
    LocalDate fechaPago,
    String documentoEstudiante,
    String nombreCompletoEstudiante,
    String nombrePrograma,
    String periodo,
    BigDecimal monto,
    String metodoPago,
    String estadoPago) {}
