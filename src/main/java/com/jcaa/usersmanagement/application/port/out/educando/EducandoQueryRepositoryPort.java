package com.jcaa.usersmanagement.application.port.out.educando;

import com.jcaa.usersmanagement.domain.model.educando.*;
import java.util.List;

public interface EducandoQueryRepositoryPort {
  List<BienCatalogoRecord> findBienesByFiltro(String tipoBien, String categoria);
  List<ProveedorEducandoRecord> findProveedoresByFiltro(String criterio);
  List<SolicitudCompraDetalleRecord> findSolicitudesByEstado(String estado);
  List<RubroConsolidadoRecord> findConsolidadoPresupuestal(int anio);
  List<OrdenCompraDetalleRecord> findOrdenesCompraByEstado(String estado);
}
