package com.jcaa.usersmanagement.application.port.in.educando;

import com.jcaa.usersmanagement.domain.model.educando.*;
import java.util.List;

public interface EducandoQueriesUseCase {
  List<BienCatalogoRecord> consultarCatalogoBienes(String tipoBien, String categoria);
  List<ProveedorEducandoRecord> buscarProveedores(String criterio);
  List<SolicitudCompraDetalleRecord> consultarSolicitudesCompra(String estado);
  List<RubroConsolidadoRecord> generarConsolidadoPresupuestal(int anio);
  List<OrdenCompraDetalleRecord> consultarOrdenesCompra(String estado);
}
