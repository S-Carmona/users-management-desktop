package com.jcaa.usersmanagement.application.port.out.export;

import java.nio.file.Path;

public interface ReportAttachmentMailPort {
  void sendReportWithAttachment(
      String toEmail, String subject, String body, Path attachmentPath);
}
