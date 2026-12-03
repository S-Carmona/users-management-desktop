package com.jcaa.usersmanagement.domain.model.educando;

import java.math.BigDecimal;

public record ProgramaConsolidadoRecord(
    String codigoPrograma,
    String nombrePrograma,
    String modalidad,
    long totalMatriculados,
    BigDecimal totalRecaudado) {}
