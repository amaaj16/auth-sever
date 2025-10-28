package com.softwhere.authseversartt.services.impl;

import com.softwhere.authseversartt.documents.OAuth2AuthorizationDoc;
import com.softwhere.authseversartt.repsitories.OAuth2AuthorizationRepository;
import com.softwhere.authseversartt.utils.converters.RegisteredClientConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OAuth2AuthorizationServiceImpl implements OAuth2AuthorizationService {

    private final OAuth2AuthorizationRepository repo;



    @Override
    public void save(OAuth2Authorization authorization) {
        OAuth2AuthorizationDoc e = new OAuth2AuthorizationDoc();
        e.setRegisteredClientId(authorization.getRegisteredClientId());
        e.setPrincipalName(authorization.getPrincipalName());
        e.setAuthorizationGrantType(authorization.getAuthorizationGrantType().getValue());
        if (authorization.getAccessToken()!=null) {
            e.setAccessTokenValue(authorization.getAccessToken().getToken().getTokenValue());
            e.setAccessTokenExpiresAt(authorization.getAccessToken().getToken().getExpiresAt().getEpochSecond());
        }
        if (authorization.getRefreshToken()!=null) {
            e.setRefreshTokenValue(authorization.getRefreshToken().getToken().getTokenValue());
            e.setRefreshTokenExpiresAt(authorization.getRefreshToken().getToken().getExpiresAt().getEpochSecond());
        }
        repo.save(e);
    }

    @Override
    public void remove(OAuth2Authorization authorization) {
        // simplistic: remove by principal + client id
        repo.findAll().stream().filter(d -> d.getRegisteredClientId().equals(authorization.getRegisteredClientId()) &&
                d.getPrincipalName().equals(authorization.getPrincipalName())).findFirst().ifPresent(d -> repo.deleteById(d.getId()));
    }

    @Override
    public OAuth2Authorization findById(String id) {
        Optional<OAuth2AuthorizationDoc> oe = repo.findById(id);
        return oe.map(this::toOAuth2Authorization).orElse(null);
    }

    @Override
    public OAuth2Authorization findByToken(String token, OAuth2TokenType tokenType) {
        return repo.findAll().stream().filter(d -> token.equals(d.getAccessTokenValue()) || token.equals(d.getRefreshTokenValue())).findFirst().map(this::toOAuth2Authorization).orElse(null);
    }

    private OAuth2Authorization toOAuth2Authorization(OAuth2AuthorizationDoc e) {
        // Very simplified reconstruction: create Authorization with minimal info (used mainly for introspect by server)
        return OAuth2Authorization.withRegisteredClient(RegisteredClientConverter.toRegisteredClient(e))
                .principalName(e.getPrincipalName())
                .authorizationGrantType(new org.springframework.security.oauth2.core.AuthorizationGrantType(e.getAuthorizationGrantType()))
                .build();
    }
}
