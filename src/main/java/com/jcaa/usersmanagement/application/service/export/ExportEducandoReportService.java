package com.jcaa.usersmanagement.application.service.export;

import com.jcaa.usersmanagement.application.port.in.export.ExportEducandoReportUseCase;
import com.jcaa.usersmanagement.application.port.out.export.ReportAttachmentMailPort;
import com.jcaa.usersmanagement.application.port.out.export.ReportExportStrategy;
import com.jcaa.usersmanagement.domain.model.export.ExportFormat;
import com.jcaa.usersmanagement.domain.model.export.ReportDocument;
import java.nio.file.Path;
import java.nio.file.Paths;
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
  public Path exportAndSendByEmail(
      final ReportDocument document,
      final ExportFormat format,
      final String recipientEmail) {
    final Path filePath = exportOnly(document, format);
    final String subject = "Educando S.A. - Reporte: " + document.title() + " (" + format.name() + ")";
    final String body =
        "Hola,\n\n"
            + "Adjunto encontraras el reporte solicitado de Educando S.A.:\n"
            + "- Reporte: " + document.title() + "\n"
            + "- Formato: " + format.name() + "\n"
            + "- Total registros: " + document.rows().size() + "\n\n"
            + "Atentamente,\nSistema de Gestion Academica - Educando S.A.";
    mailPort.sendReportWithAttachment(recipientEmail, subject, body, filePath);
    return filePath;
  }
}
