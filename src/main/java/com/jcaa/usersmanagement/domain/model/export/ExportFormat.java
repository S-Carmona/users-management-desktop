package com.jcaa.usersmanagement.domain.model.export;

public enum ExportFormat {
  JSON("json"),
  EXCEL("xlsx"),
  PDF("pdf");

  private final String extension;

  ExportFormat(final String extension) {
    this.extension = extension;
  }

  public String extension() {
    return extension;
  }
}
