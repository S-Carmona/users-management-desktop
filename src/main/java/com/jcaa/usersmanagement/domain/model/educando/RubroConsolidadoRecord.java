package com.jcaa.usersmanagement.domain.model.educando;

import java.math.BigDecimal;

public record RubroConsolidadoRecord(
    int idRubro,
    String nombreRubro,
    int anio,
    BigDecimal presupuestoAsignado,
    long totalSolicitudes,
    BigDecimal totalComprometido,
    BigDecimal saldoDisponible) {}
