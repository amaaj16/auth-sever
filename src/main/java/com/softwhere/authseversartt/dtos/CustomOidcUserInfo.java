package com.softwhere.authseversartt.dtos;

import org.springframework.security.oauth2.core.oidc.OidcUserInfo;

import java.util.Map;

public class CustomOidcUserInfo extends OidcUserInfo {

    public CustomOidcUserInfo(Map<String, Object> claims) {
        super(claims);
    }
}
