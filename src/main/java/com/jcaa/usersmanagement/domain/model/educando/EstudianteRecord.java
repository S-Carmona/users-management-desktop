package com.jcaa.usersmanagement.domain.model.educando;

public record EstudianteRecord(
    String id,
    String documento,
    String nombres,
    String apellidos,
    String email,
    String telefono,
    String estado) {}
