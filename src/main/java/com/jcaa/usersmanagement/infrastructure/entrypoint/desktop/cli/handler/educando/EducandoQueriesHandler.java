package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.educando;

import com.jcaa.usersmanagement.domain.model.educando.*;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.EducandoController;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class EducandoQueriesHandler implements OperationHandler {

  private final EducandoController controller;
  private final ConsoleIO console;

  @Override
  public void handle() {
    while (true) {
      console.println("\n  ======================================================");
      console.println("    CEA 8: Educando S.A. - Consultas SQL (Aiven MySQL)");
      console.println("  ======================================================");
      console.println("    [1] Catalogo de Bienes y Stock (JOIN 3 tablas)");
      console.println("    [2] Proveedores y Resumen de Operaciones (LIKE)");
      console.println("    [3] Solicitudes de Compra Detalladas (JOIN 4 tablas)");
      console.println("    [4] Consolidado Presupuestal por Rubro (COUNT & SUM)");
      console.println("    [5] Ordenes de Compra por Proveedor (JOIN 4 tablas)");
      console.println("    [0] Volver al menu principal");
      console.println("  ======================================================");

      final int opt = console.readInt("  Seleccione consulta (0-5): ");
      if (opt == 0) return;

      try {
        switch (opt) {
          case 1 -> runBienes();
          case 2 -> runProveedores();
          case 3 -> runSolicitudes();
          case 4 -> runConsolidadoPresupuestal();
          case 5 -> runOrdenesCompra();
          default -> console.println("  Opcion invalida.");
        }
      } catch (final RuntimeException ex) {
        console.println("  [ERROR BD REMOTA] No se pudo completar la consulta: " + ex.getMessage());
        console.println("  Volviendo al menu de consultas...");
      }
    }
  }

  private void runBienes() {
    final String tipo =
        console.readOptional("  Tipo de bien (ACTIVO_FIJO / SUMINISTRO / TODOS) [TODOS]: ");
    final String cat =
        console.readOptional("  Filtrar por categoria (Enter para todas): ");
    final List<BienCatalogoRecord> rows = controller.consultarCatalogoBienes(tipo, cat);
    console.println("\n  Resultados (" + rows.size() + " bienes):");
    for (final BienCatalogoRecord r : rows) {
      console.println(
          String.format(
              "  - [%s] %s | Tipo: %s | Cat: %s | Unidad: %s | StockMin: %d | Reorden: %d",
              r.codigoUniversal(),
              r.nombreBien(),
              r.tipoBien(),
              r.categoria(),
              r.unidadMedida(),
              r.stockMinimo(),
              r.nivelReorden()));
    }
  }

  private void runProveedores() {
    final String crit =
        console.readOptional("  Buscar proveedor por NIT o nombre (Enter para todos): ");
    final List<ProveedorEducandoRecord> rows = controller.buscarProveedores(crit);
    console.println("\n  Resultados (" + rows.size() + " proveedores):");
    for (final ProveedorEducandoRecord r : rows) {
      console.println(
          String.format(
              "  - NIT: %s | %s | Cotizaciones: %d | Ordenes Compra: %d",
              r.nit(), r.nombre(), r.totalCotizaciones(), r.totalOrdenes()));
    }
  }

  private void runSolicitudes() {
    final String est =
        console.readOptional("  Estado solicitud (APROBADA / PENDIENTE / TODOS) [TODOS]: ");
    final List<SolicitudCompraDetalleRecord> rows = controller.consultarSolicitudesCompra(est);
    console.println("\n  Resultados (" + rows.size() + " solicitudes):");
    for (final SolicitudCompraDetalleRecord r : rows) {
      console.println(
          String.format(
              "  - Sol #%d (%s) | %s (%s) | CC: %s | Rubro: %s | Total: $%s | Estado: %s",
              r.nroConsecutivo(),
              r.fecha(),
              r.solicitante(),
              r.cargoSolicitante(),
              r.centroCostos(),
              r.rubroPresupuestal(),
              r.total().toPlainString(),
              r.estado()));
    }
  }

  private void runConsolidadoPresupuestal() {
    final String anioStr =
        console.readOptional("  Anio presupuestal (ej. 2026, Enter para todos): ");
    final int anio = anioStr.isBlank() ? 0 : Integer.parseInt(anioStr.trim());
    final List<RubroConsolidadoRecord> rows = controller.generarConsolidadoPresupuestal(anio);
    console.println("\n  Consolidado Presupuestal (" + rows.size() + " rubros):");
    for (final RubroConsolidadoRecord r : rows) {
      console.println(
          String.format(
              "  - [%d] %s (%d) | Asignado: $%s | Solicitudes: %d | Comprometido: $%s | Disponible: $%s",
              r.idRubro(),
              r.nombreRubro(),
              r.anio(),
              r.presupuestoAsignado().toPlainString(),
              r.totalSolicitudes(),
              r.totalComprometido().toPlainString(),
              r.saldoDisponible().toPlainString()));
    }
  }

  private void runOrdenesCompra() {
    final String est =
        console.readOptional("  Estado orden (ENTREGADA / APROBADA / TODOS) [TODOS]: ");
    final List<OrdenCompraDetalleRecord> rows = controller.consultarOrdenesCompra(est);
    console.println("\n  Resultados (" + rows.size() + " ordenes de compra):");
    for (final OrdenCompraDetalleRecord r : rows) {
      console.println(
          String.format(
              "  - OC #%d (%s) | Prov: %s (%s) | Sol #%d | Total: $%s | Estado: %s | Aprobo: %s",
              r.nroOrden(),
              r.fechaOrden(),
              r.nombreProveedor(),
              r.nitProveedor(),
              r.nroSolicitud(),
              r.montoTotal().toPlainString(),
              r.estado(),
              r.aprobador()));
    }
  }
}
