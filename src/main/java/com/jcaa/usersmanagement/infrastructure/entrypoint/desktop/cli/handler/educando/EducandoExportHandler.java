package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.educando;

import com.jcaa.usersmanagement.application.port.in.export.ExportEducandoReportUseCase;
import com.jcaa.usersmanagement.application.port.in.export.ExportEducandoReportUseCase.ExportNotificationResult;
import com.jcaa.usersmanagement.domain.model.educando.*;
import com.jcaa.usersmanagement.domain.model.export.ExportFormat;
import com.jcaa.usersmanagement.domain.model.export.ReportDocument;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.EducandoController;
import java.nio.file.Path;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class EducandoExportHandler implements OperationHandler {

  private final EducandoController educandoController;
  private final ExportEducandoReportUseCase exportUseCase;
  private final ConsoleIO console;

  @Override
  public void handle() {
    console.println("\n  ======================================================");
    console.println("    Exportar Reportes CEA 8 (Strategy) + Brevo SMTP");
    console.println("  ======================================================");
    console.println("    [1] Catalogo de Bienes y Stock");
    console.println("    [2] Proveedores y Resumen de Operaciones");
    console.println("    [3] Solicitudes de Compra Detalladas (JOIN 4 tablas)");
    console.println("    [4] Consolidado Presupuestal por Rubro (COUNT & SUM)");
    console.println("    [5] Ordenes de Compra por Proveedor (JOIN 4 tablas)");
    console.println("    [0] Volver");
    console.println("  ======================================================");

    final int reportOpt = console.readInt("  Seleccione reporte a exportar (0-5): ");
    if (reportOpt == 0) return;

    final ReportDocument document;
    try {
      document = buildReportDocument(reportOpt);
    } catch (final RuntimeException ex) {
      console.println("  [ERROR BD REMOTA] No se pudieron obtener datos para exportar: " + ex.getMessage());
      return;
    }

    if (document == null) {
      console.println("  Opcion de reporte invalida.");
      return;
    }

    console.println("\n  Seleccione formato de exportacion (Patron Strategy):");
    console.println("    [1] JSON (.json)");
    console.println("    [2] Excel (.xlsx)");
    console.println("    [3] PDF (.pdf)");
    final int fmtOpt = console.readInt("  Formato (1-3): ");

    final ExportFormat format =
        switch (fmtOpt) {
          case 1 -> ExportFormat.JSON;
          case 2 -> ExportFormat.EXCEL;
          case 3 -> ExportFormat.PDF;
          default -> null;
        };

    if (format == null) {
      console.println("  Formato invalido.");
      return;
    }

    final String sendMail =
        console.readOptional("  Desea enviarlo por correo con Brevo? (S/N): ").toUpperCase();

    if ("S".equals(sendMail)) {
      final String email = console.readRequired("  Correo destinatario: ");
      final ExportNotificationResult res =
          exportUseCase.exportAndSendByEmail(document, format, email);
      console.println("  [1/2] Estado de exportacion: OK -> Archivo conservado en: " + res.filePath());
      console.println(
          "  [2/2] Estado de notificacion: "
              + (res.emailSent() ? "OK -> " : "ERROR -> ")
              + res.emailStatusMessage());
    } else {
      final Path generated = exportUseCase.exportOnly(document, format);
      console.println("  [1/2] Estado de exportacion: OK -> Archivo generado en: " + generated);
      console.println("  [2/2] Estado de notificacion: OMITIDA por el usuario.");
    }
  }

  private ReportDocument buildReportDocument(final int opt) {
    return switch (opt) {
      case 1 -> {
        final List<BienCatalogoRecord> data =
            educandoController.consultarCatalogoBienes("TODOS", "");
        yield new ReportDocument(
            "Catalogo de Bienes y Stock",
            "educando_catalogo_bienes",
            List.of("Codigo", "Bien", "Tipo", "Categoria", "Unidad", "Stock Min", "Reorden"),
            data.stream()
                .map(
                    b ->
                        List.of(
                            b.codigoUniversal(),
                            b.nombreBien(),
                            b.tipoBien(),
                            b.categoria(),
                            b.unidadMedida(),
                            String.valueOf(b.stockMinimo()),
                            String.valueOf(b.nivelReorden())))
                .toList());
      }
      case 2 -> {
        final List<ProveedorEducandoRecord> data = educandoController.buscarProveedores("");
        yield new ReportDocument(
            "Proveedores y Resumen de Operaciones",
            "educando_proveedores",
            List.of("NIT", "Proveedor", "Cotizaciones", "Ordenes Compra"),
            data.stream()
                .map(
                    p ->
                        List.of(
                            p.nit(),
                            p.nombre(),
                            String.valueOf(p.totalCotizaciones()),
                            String.valueOf(p.totalOrdenes())))
                .toList());
      }
      case 3 -> {
        final List<SolicitudCompraDetalleRecord> data =
            educandoController.consultarSolicitudesCompra("TODOS");
        yield new ReportDocument(
            "Solicitudes de Compra Detalladas",
            "educando_solicitudes_compra",
            List.of("Consecutivo", "Fecha", "Solicitante", "Centro Costos", "Rubro", "Total", "Estado"),
            data.stream()
                .map(
                    s ->
                        List.of(
                            String.valueOf(s.nroConsecutivo()),
                            s.fecha().toString(),
                            s.solicitante(),
                            s.centroCostos(),
                            s.rubroPresupuestal(),
                            s.total().toPlainString(),
                            s.estado()))
                .toList());
      }
      case 4 -> {
        final List<RubroConsolidadoRecord> data =
            educandoController.generarConsolidadoPresupuestal(0);
        yield new ReportDocument(
            "Consolidado Presupuestal por Rubro",
            "educando_consolidado_presupuestal",
            List.of("ID", "Rubro", "Anio", "Asignado", "Solicitudes", "Comprometido", "Disponible"),
            data.stream()
                .map(
                    c ->
                        List.of(
                            String.valueOf(c.idRubro()),
                            c.nombreRubro(),
                            String.valueOf(c.anio()),
                            c.presupuestoAsignado().toPlainString(),
                            String.valueOf(c.totalSolicitudes()),
                            c.totalComprometido().toPlainString(),
                            c.saldoDisponible().toPlainString()))
                .toList());
      }
      case 5 -> {
        final List<OrdenCompraDetalleRecord> data =
            educandoController.consultarOrdenesCompra("TODOS");
        yield new ReportDocument(
            "Ordenes de Compra por Proveedor",
            "educando_ordenes_compra",
            List.of("Orden", "Fecha", "NIT", "Proveedor", "Solicitud", "Monto Total", "Estado", "Aprobador"),
            data.stream()
                .map(
                    oc ->
                        List.of(
                            String.valueOf(oc.nroOrden()),
                            oc.fechaOrden().toString(),
                            oc.nitProveedor(),
                            oc.nombreProveedor(),
                            String.valueOf(oc.nroSolicitud()),
                            oc.montoTotal().toPlainString(),
                            oc.estado(),
                            oc.aprobador()))
                .toList());
      }
      default -> null;
    };
  }
}
