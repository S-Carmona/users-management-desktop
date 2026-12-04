package com.jcaa.usersmanagement.application.port.in.export;

import com.jcaa.usersmanagement.domain.model.export.ExportFormat;
import com.jcaa.usersmanagement.domain.model.export.ReportDocument;
import java.nio.file.Path;

public interface ExportEducandoReportUseCase {
  record ExportNotificationResult(
      Path filePath,
      boolean emailRequested,
      boolean emailSent,
      String emailStatusMessage) {}

  Path exportOnly(ReportDocument document, ExportFormat format);
  ExportNotificationResult exportAndSendByEmail(
      ReportDocument document, ExportFormat format, String recipientEmail);
}
