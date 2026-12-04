package com.jcaa.usersmanagement.application.service.export;

import com.jcaa.usersmanagement.application.port.in.export.ExportEducandoReportUseCase;
import com.jcaa.usersmanagement.application.port.out.export.ReportAttachmentMailPort;
import com.jcaa.usersmanagement.application.port.out.export.ReportExportStrategy;
import com.jcaa.usersmanagement.domain.model.export.ExportFormat;
import com.jcaa.usersmanagement.domain.model.export.ReportDocument;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ExportEducandoReportService implements ExportEducandoReportUseCase {

  private final Map<ExportFormat, ReportExportStrategy> strategies;
  private final ReportAttachmentMailPort mailPort;
  private final Path outputDir;

  public ExportEducandoReportService(
      final List<ReportExportStrategy> strategyList,
      final ReportAttachmentMailPort mailPort) {
    this.strategies = new EnumMap<>(ExportFormat.class);
    for (final ReportExportStrategy strategy : strategyList) {
      this.strategies.put(strategy.supportedFormat(), strategy);
    }
    this.mailPort = mailPort;
    this.outputDir = Paths.get("exports");
  }

  @Override
  public Path exportOnly(final ReportDocument document, final ExportFormat format) {
    final ReportExportStrategy strategy = strategies.get(format);
    if (strategy == null) {
      throw new IllegalArgumentException("Formato de exportacion no soportado: " + format);
    }
    return strategy.export(document, outputDir);
  }

  @Override
  public ExportNotificationResult exportAndSendByEmail(
      final ReportDocument document,
      final ExportFormat format,
      final String recipientEmail) {
    final Path filePath = exportOnly(document, format);
    final String fechaGeneracion =
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    final String subject =
        "Educando S.A. - Reporte: " + document.title() + " (" + format.name() + ")";
    final String body =
        "Hola,\n\n"
            + "Se ha generado un reporte desde la aplicacion de consola Educando S.A. (CEA 8):\n"
            + "- Consulta / Reporte: " + document.title() + "\n"
            + "- Fecha de generacion: " + fechaGeneracion + "\n"
            + "- Formato exportado: " + format.name() + "\n"
            + "- Cantidad de registros: " + document.rows().size() + "\n\n"
            + "Atentamente,\nSistema de Gestion de Compras e Inventario - Educando S.A.";
    try {
      mailPort.sendReportWithAttachment(recipientEmail, subject, body, filePath);
      return new ExportNotificationResult(
          filePath, true, true, "Correo enviado exitosamente via Brevo a: " + recipientEmail);
    } catch (final RuntimeException ex) {
      return new ExportNotificationResult(
          filePath,
          true,
          false,
          "Fallo el envio de correo (" + ex.getMessage() + "). El archivo local se conservo.");
    }
  }
}
