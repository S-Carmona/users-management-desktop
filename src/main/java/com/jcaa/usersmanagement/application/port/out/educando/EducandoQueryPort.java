package com.jcaa.usersmanagement.application.port.out.educando;

import com.jcaa.usersmanagement.domain.model.educando.*;
import java.util.List;

public interface EducandoQueryPort {
  List<ProgramaAcademicoRecord> findProgramasByEstadoAndModalidad(String estado, String modalidad);
  List<EstudianteRecord> searchEstudiantesByDocumentoOrNombre(String filtro);
  List<MatriculaDetalleRecord> findMatriculasByPeriodo(String periodo);
  List<ProgramaConsolidadoRecord> getConsolidadoFinancieroPorPrograma(String estadoMatricula);
  List<PagoDetalleRecord> findPagosByEstadoAndMetodo(String estadoPago, String metodoPago);
}
