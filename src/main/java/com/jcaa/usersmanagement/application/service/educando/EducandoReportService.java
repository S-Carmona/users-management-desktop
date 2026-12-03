package com.jcaa.usersmanagement.application.service.educando;

import com.jcaa.usersmanagement.application.port.in.educando.EducandoReportUseCase;
import com.jcaa.usersmanagement.application.port.out.educando.EducandoQueryPort;
import com.jcaa.usersmanagement.domain.model.educando.*;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class EducandoReportService implements EducandoReportUseCase {

  private final EducandoQueryPort queryPort;

  @Override
  public List<ProgramaAcademicoRecord> consultarProgramas(
      final String estado, final String modalidad) {
    return queryPort.findProgramasByEstadoAndModalidad(estado, modalidad);
  }

  @Override
  public List<EstudianteRecord> buscarEstudiantes(final String filtro) {
    return queryPort.searchEstudiantesByDocumentoOrNombre(filtro);
  }

  @Override
  public List<MatriculaDetalleRecord> consultarMatriculasPorPeriodo(final String periodo) {
    return queryPort.findMatriculasByPeriodo(periodo);
  }

  @Override
  public List<ProgramaConsolidadoRecord> generarConsolidadoPorPrograma(
      final String estadoMatricula) {
    return queryPort.getConsolidadoFinancieroPorPrograma(estadoMatricula);
  }

  @Override
  public List<PagoDetalleRecord> consultarPagos(
      final String estadoPago, final String metodoPago) {
    return queryPort.findPagosByEstadoAndMetodo(estadoPago, metodoPago);
  }
}
