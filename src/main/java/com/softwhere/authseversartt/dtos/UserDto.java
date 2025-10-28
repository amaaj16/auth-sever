package com.softwhere.authseversartt.dtos;

import lombok.Builder;

import java.util.Set;
@Builder
public record UserDto(
        String id,
        String username,
        String password,
        String nombre,
        String apPaterno,
        String apMaterno,
        String email,
        Set<String> rol,
        Set<String> permisos,
        boolean activo,
        Set<String> sucursal,
        String linea,
        String pswMd5,
        boolean cambiaPsw,
        boolean enCambiaPsw,
        long ultimoCambio,
        boolean admonTransporte,
        String impresora,
        String usuarioRed,
        String usuarioCreacion,
        long ultimoIngreso,
        boolean eliminadoPorInactividad,
        long fechaEliminado,
        long fechaCreacion,
        String idArea,
        boolean sistemas,
        String pswBcrypt,
        boolean migBcrypt) {
}
