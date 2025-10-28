package com.softwhere.authseversartt.utils.converters;

import com.softwhere.authseversartt.documents.UserDoc;
import com.softwhere.authseversartt.dtos.UserDto;
import lombok.experimental.UtilityClass;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
@UtilityClass
public class UserConverter {

    public  OidcUserInfo createUser(UserDoc userDoc) {
        return OidcUserInfo.builder()
                .subject(userDoc.getUsername())
                .name(userDoc.getUsername())
                .givenName(userDoc.getNombre())
                .familyName(userDoc.getApPaterno())
                .middleName(userDoc.getApMaterno())
                .nickname("User")
                .email(userDoc.getEmail())
                .emailVerified(true)
                .updatedAt(String.valueOf(userDoc.getUltimoCambio()))
                .build();
    }

    public UserDto toUserDTO(UserDoc userDoc){
        return UserDto.builder().id(userDoc.getId())
                .username(userDoc.getUsername())
                .nombre(userDoc.getNombre())
                .apPaterno(userDoc.getApPaterno())
                .apMaterno(userDoc.getApMaterno())
                .email(userDoc.getEmail())
                .rol(userDoc.getRol())
                .permisos(userDoc.getPermisos())
                .activo(userDoc.isActivo())
                .sucursal(userDoc.getSucursal())
                .linea(userDoc.getLinea())
                .pswMd5(userDoc.getPswMd5())
                .cambiaPsw(userDoc.isCambiaPsw())
                .enCambiaPsw(userDoc.isEnCambiaPsw())
                .ultimoCambio(userDoc.getUltimoCambio())
                .admonTransporte(userDoc.isAdmonTransporte())
                .impresora(userDoc.getImpresora())
                .usuarioRed(userDoc.getUsuarioRed())
                .usuarioCreacion(userDoc.getUsuarioCreacion())
                .ultimoIngreso(userDoc.getUltimoIngreso())
                .eliminadoPorInactividad(userDoc.isEliminadoPorInactividad())
                .fechaEliminado(userDoc.getFechaEliminado())
                .fechaCreacion(userDoc.getFechaCreacion())
                .idArea(userDoc.getIdArea())
                .sistemas(userDoc.isSistemas())
                .pswBcrypt(userDoc.getPswBcrypt())
                .migBcrypt(userDoc.isMigBcrypt())
                .build();
    }
    public UserDoc toUserDoc(UserDto userDto){
        UserDoc userDoc = new UserDoc();
        userDoc.setUsername(userDto.username());
        userDoc.setNombre(userDto.nombre());
        userDoc.setApPaterno(userDto.apPaterno());
        userDoc.setApMaterno(userDto.apMaterno());
        userDoc.setEmail(userDto.email());
        userDoc.setRol(userDto.rol());
        userDoc.setPermisos(userDto.permisos());
        userDoc.setActivo(userDto.activo());
        userDoc.setSucursal(userDto.sucursal());
        userDoc.setLinea(userDto.linea());
        userDoc.setPswMd5(userDto.pswMd5());
        userDoc.setCambiaPsw(userDto.cambiaPsw());
        userDoc.setEnCambiaPsw(userDto.enCambiaPsw());
        userDoc.setUltimoCambio(userDto.ultimoCambio());
        userDoc.setAdmonTransporte(userDto.admonTransporte());
        userDoc.setImpresora(userDto.impresora());
        userDoc.setUsuarioRed(userDto.usuarioRed());
        userDoc.setUsuarioCreacion(userDto.usuarioCreacion());
        userDoc.setUltimoIngreso(userDto.ultimoIngreso());
        userDoc.setEliminadoPorInactividad(userDto.eliminadoPorInactividad());
        userDoc.setFechaEliminado(userDto.fechaEliminado());
        userDoc.setFechaCreacion(userDto.fechaCreacion());
        userDoc.setIdArea(userDto.idArea());
        userDoc.setSistemas(userDto.sistemas());
        userDoc.setPswBcrypt(userDto.pswBcrypt());
        userDoc.setMigBcrypt(userDto.migBcrypt());
        return userDoc;
    }
}
