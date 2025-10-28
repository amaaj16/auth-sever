package com.softwhere.authseversartt.documents;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Set;

@Document(collection = "users")
@Data
@NoArgsConstructor
public  class UserDoc {
    @Id
    private String id;

    @Indexed(unique = true)
    private String username;
    private String password;
    private String nombre;
    private String apPaterno;
    private String apMaterno;
    private String email;
    private Set<String> rol;
    private Set<String> permisos;
    private boolean Activo;
    private Set<String> sucursal;
    private String linea;
    private String pswMd5;
    private boolean cambiaPsw;
    private boolean enCambiaPsw;
    private long ultimoCambio;
    private boolean admonTransporte;
    private String impresora;
    private String usuarioRed;
    private String usuarioCreacion;
    private long ultimoIngreso;
    private boolean eliminadoPorInactividad;
    private long fechaEliminado;
    private long fechaCreacion;
    private String idArea;
    private boolean sistemas;
    private String pswBcrypt;
    private boolean migBcrypt;

}
