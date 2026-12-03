package com.jcaa.usersmanagement.application.port.in.educando;

import com.jcaa.usersmanagement.domain.model.educando.*;
import java.util.List;

public interface EducandoReportUseCase {
  List<ProgramaAcademicoRecord> consultarProgramas(String estado, String modalidad);
  List<EstudianteRecord> buscarEstudiantes(String filtro);
  List<MatriculaDetalleRecord> consultarMatriculasPorPeriodo(String periodo);
  List<ProgramaConsolidadoRecord> generarConsolidadoPorPrograma(String estadoMatricula);
  List<PagoDetalleRecord> consultarPagos(String estadoPago, String metodoPago);
}
