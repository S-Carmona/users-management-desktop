package com.jcaa.usersmanagement.domain.model.export;

import java.util.List;

public record ReportDocument(
    String title,
    String fileBaseName,
    List<String> headers,
    List<List<String>> rows) {}
