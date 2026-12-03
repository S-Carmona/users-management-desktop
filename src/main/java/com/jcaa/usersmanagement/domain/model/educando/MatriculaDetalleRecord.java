package com.jcaa.usersmanagement.domain.model.educando;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MatriculaDetalleRecord(
    String matriculaId,
    String periodo,
    LocalDate fechaMatricula,
    String documentoEstudiante,
    String nombreCompletoEstudiante,
    String codigoPrograma,
    String nombrePrograma,
    BigDecimal valorTotal,
    String estadoMatricula) {}
