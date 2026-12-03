package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.educando.EducandoReportUseCase;
import com.jcaa.usersmanagement.domain.model.educando.*;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class EducandoController {

  private final EducandoReportUseCase reportUseCase;

  public List<ProgramaAcademicoRecord> consultarProgramas(
      final String estado, final String modalidad) {
    return reportUseCase.consultarProgramas(estado, modalidad);
  }

  public List<EstudianteRecord> buscarEstudiantes(final String filtro) {
    return reportUseCase.buscarEstudiantes(filtro);
  }

  public List<MatriculaDetalleRecord> consultarMatriculasPorPeriodo(final String periodo) {
    return reportUseCase.consultarMatriculasPorPeriodo(periodo);
  }

  public List<ProgramaConsolidadoRecord> generarConsolidadoPorPrograma(
      final String estadoMatricula) {
    return reportUseCase.generarConsolidadoPorPrograma(estadoMatricula);
  }

  public List<PagoDetalleRecord> consultarPagos(
      final String estadoPago, final String metodoPago) {
    return reportUseCase.consultarPagos(estadoPago, metodoPago);
  }
}
