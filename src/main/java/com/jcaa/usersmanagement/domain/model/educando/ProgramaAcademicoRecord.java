package com.jcaa.usersmanagement.domain.model.educando;

import java.math.BigDecimal;

public record ProgramaAcademicoRecord(
    String id,
    String codigo,
    String nombre,
    String modalidad,
    BigDecimal valorMatricula,
    String estado) {}
