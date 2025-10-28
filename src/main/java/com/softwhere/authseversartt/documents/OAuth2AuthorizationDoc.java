package com.softwhere.authseversartt.documents;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "authorizations")
@Data
public class OAuth2AuthorizationDoc {
    @Id
    private String id;
    private String registeredClientId;
    private String principalName;
    private String authorizationGrantType;
    private String accessTokenValue;
    private Long accessTokenExpiresAt;
    private String refreshTokenValue;
    private Long refreshTokenExpiresAt;

  }
