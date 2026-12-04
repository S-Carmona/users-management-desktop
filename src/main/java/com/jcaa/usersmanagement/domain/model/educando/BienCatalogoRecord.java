package com.jcaa.usersmanagement.domain.model.educando;

public record BienCatalogoRecord(
    String codigoUniversal,
    String nombreBien,
    String tipoBien,
    String categoria,
    String unidadMedida,
    int stockMinimo,
    int nivelReorden) {}
