package com.jcaa.usersmanagement.infrastructure.adapter.email;

import com.jcaa.usersmanagement.application.port.out.export.ReportAttachmentMailPort;
import java.nio.file.Path;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class BrevoAttachmentEmailAdapter implements ReportAttachmentMailPort {

  private final SmtpConfig smtpConfig;

  @Override
  public void sendReportWithAttachment(
      final String toEmail,
      final String subject,
      final String body,
      final Path attachmentPath) {
    final Properties props = new Properties();
    props.put("mail.smtp.auth", "true");
    props.put("mail.smtp.starttls.enable", "true");
    props.put("mail.smtp.host", smtpConfig.host());
    props.put("mail.smtp.port", String.valueOf(smtpConfig.port()));

    final Session session =
        Session.getInstance(
            props,
            new Authenticator() {
              @Override
              protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(smtpConfig.username(), smtpConfig.password());
              }
            });

    try {
      final Message message = new MimeMessage(session);
      message.setFrom(new InternetAddress(smtpConfig.fromAddress(), smtpConfig.fromName()));
      message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
      message.setSubject(subject);

      final MimeBodyPart textPart = new MimeBodyPart();
      textPart.setText(body, "UTF-8");

      final MimeBodyPart attachmentPart = new MimeBodyPart();
      attachmentPart.attachFile(attachmentPath.toFile());

      final Multipart multipart = new MimeMultipart();
      multipart.addBodyPart(textPart);
      multipart.addBodyPart(attachmentPart);

      message.setContent(multipart);
      Transport.send(message);
    } catch (final Exception ex) {
      throw new IllegalStateException("Error enviando correo con adjunto via Brevo SMTP: " + ex.getMessage(), ex);
    }
  }
}
