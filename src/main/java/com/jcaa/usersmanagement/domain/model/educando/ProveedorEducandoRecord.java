package com.jcaa.usersmanagement.domain.model.educando;

public record ProveedorEducandoRecord(
    String nit,
    String nombre,
    int totalCotizaciones,
    int totalOrdenes) {}
