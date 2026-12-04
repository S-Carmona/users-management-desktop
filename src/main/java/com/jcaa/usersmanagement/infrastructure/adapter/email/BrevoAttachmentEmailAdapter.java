package com.jcaa.usersmanagement.infrastructure.adapter.email;

import com.jcaa.usersmanagement.application.port.out.export.ReportAttachmentMailPort;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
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
    try {
      final byte[] fileBytes = Files.readAllBytes(attachmentPath);
      final String base64Content = Base64.getEncoder().encodeToString(fileBytes);
      final String fileName = attachmentPath.getFileName().toString();

      final String jsonPayload =
          String.format(
              "{\"sender\":{\"name\":\"%s\",\"email\":\"%s\"},"
                  + "\"to\":[{\"email\":\"%s\"}],"
                  + "\"subject\":\"%s\","
                  + "\"textContent\":\"%s\","
                  + "\"attachment\":[{\"content\":\"%s\",\"name\":\"%s\"}]}",
              escapeJson(smtpConfig.fromName()),
              escapeJson(smtpConfig.fromAddress()),
              escapeJson(toEmail),
              escapeJson(subject),
              escapeJson(body),
              base64Content,
              escapeJson(fileName));

      final HttpRequest request =
          HttpRequest.newBuilder()
              .uri(URI.create("https://api.brevo.com/v3/smtp/email"))
              .header("accept", "application/json")
              .header("api-key", smtpConfig.password())
              .header("content-type", "application/json")
              .POST(HttpRequest.BodyPublishers.ofString(jsonPayload, StandardCharsets.UTF_8))
              .build();

      final HttpResponse<String> response =
          HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

      if (response.statusCode() < 200 || response.statusCode() >= 300) {
        throw new IllegalStateException(
            "Brevo API HTTP " + response.statusCode() + ": " + response.body());
      }
    } catch (final Exception ex) {
      throw new IllegalStateException(
          "Error enviando correo con adjunto via Brevo: " + ex.getMessage(), ex);
    }
  }

  private static String escapeJson(final String text) {
    if (text == null) {
      return "";
    }
    return text.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\r", "")
        .replace("\n", "\\n");
  }
}