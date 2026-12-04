package com.jcaa.usersmanagement.application.service.educando;

import com.jcaa.usersmanagement.application.port.in.educando.EducandoQueriesUseCase;
import com.jcaa.usersmanagement.application.port.out.educando.EducandoQueryRepositoryPort;
import com.jcaa.usersmanagement.domain.model.educando.*;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class EducandoReportService implements EducandoQueriesUseCase {

  private final EducandoQueryRepositoryPort repository;

  @Override
  public List<BienCatalogoRecord> consultarCatalogoBienes(
      final String tipoBien, final String categoria) {
    return repository.findBienesByFiltro(tipoBien, categoria);
  }

  @Override
  public List<ProveedorEducandoRecord> buscarProveedores(final String criterio) {
    return repository.findProveedoresByFiltro(criterio);
  }

  @Override
  public List<SolicitudCompraDetalleRecord> consultarSolicitudesCompra(final String estado) {
    return repository.findSolicitudesByEstado(estado);
  }

  @Override
  public List<RubroConsolidadoRecord> generarConsolidadoPresupuestal(final int anio) {
    return repository.findConsolidadoPresupuestal(anio);
  }

  @Override
  public List<OrdenCompraDetalleRecord> consultarOrdenesCompra(final String estado) {
    return repository.findOrdenesCompraByEstado(estado);
  }
}
