package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.educando.EducandoQueriesUseCase;
import com.jcaa.usersmanagement.domain.model.educando.*;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class EducandoController {

  private final EducandoQueriesUseCase useCase;

  public List<BienCatalogoRecord> consultarCatalogoBienes(
      final String tipoBien, final String categoria) {
    return useCase.consultarCatalogoBienes(tipoBien, categoria);
  }

  public List<ProveedorEducandoRecord> buscarProveedores(final String criterio) {
    return useCase.buscarProveedores(criterio);
  }

  public List<SolicitudCompraDetalleRecord> consultarSolicitudesCompra(final String estado) {
    return useCase.consultarSolicitudesCompra(estado);
  }

  public List<RubroConsolidadoRecord> generarConsolidadoPresupuestal(final int anio) {
    return useCase.generarConsolidadoPresupuestal(anio);
  }

  public List<OrdenCompraDetalleRecord> consultarOrdenesCompra(final String estado) {
    return useCase.consultarOrdenesCompra(estado);
  }
}
