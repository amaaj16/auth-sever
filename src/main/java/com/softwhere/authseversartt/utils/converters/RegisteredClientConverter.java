package com.softwhere.authseversartt.utils.converters;

import com.softwhere.authseversartt.documents.OAuth2AuthorizationDoc;
import com.softwhere.authseversartt.documents.RegisteredClientDoc;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;

public class RegisteredClientConverter {

    public static RegisteredClientDoc fromRegisteredClient(RegisteredClient rc) {
        RegisteredClientDoc d = new RegisteredClientDoc();
        d.setClientId(rc.getClientId());
        if (rc.getClientSecret() != null) d.setClientSecret(rc.getClientSecret());
        d.setRedirectUris(rc.getRedirectUris());
        d.setScopes(rc.getScopes());
        d.setAuthorizationGrantTypes(rc.getAuthorizationGrantTypes());
        d.setClientSettings(rc.getClientSettings());
        return d;
    }

    public static RegisteredClient toRegisteredClient(RegisteredClientDoc doc) {
        RegisteredClient.Builder b = RegisteredClient.withId(doc.getId() == null ? java.util.UUID.randomUUID().toString() : doc.getId())
                .clientId(doc.getClientId());
        if (doc.getClientSecret() != null) b.clientSecret(doc.getClientSecret());
        if (doc.getRedirectUris() != null) doc.getRedirectUris().forEach(b::redirectUri);
        if (doc.getAuthorizationGrantTypes() != null && !doc.getAuthorizationGrantTypes().isEmpty()) {
            doc.getAuthorizationGrantTypes()
                    .forEach(gt -> b.authorizationGrantType(new AuthorizationGrantType(gt.getValue())));
        } else {
            // Grant type por defecto si no hay ninguno configurado
            b.authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS);
        }
        b.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST);
        // o CLIENT_SECRET_POST

        if (doc.getScopes() != null) doc.getScopes().forEach(b::scope);
        b.clientSettings(doc.getClientSettings());
        return b.build();
    }

    public static RegisteredClient toRegisteredClient(OAuth2AuthorizationDoc doc) {
        RegisteredClient.Builder b = RegisteredClient.withId(doc.getId() == null ? java.util.UUID.randomUUID().toString() : doc.getId())
                .clientId(doc.getId());
        if (doc.getRegisteredClientId() != null) b.clientId(doc.getRegisteredClientId());
        if (doc.getPrincipalName() != null) b.clientName(doc.getPrincipalName());
        return b.build();
    }
}
