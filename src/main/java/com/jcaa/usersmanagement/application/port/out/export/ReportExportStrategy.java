package com.jcaa.usersmanagement.application.port.out.export;

import com.jcaa.usersmanagement.domain.model.export.ExportFormat;
import com.jcaa.usersmanagement.domain.model.export.ReportDocument;
import java.nio.file.Path;

public interface ReportExportStrategy {
  ExportFormat supportedFormat();
  Path export(ReportDocument document, Path outputDirectory);
}
